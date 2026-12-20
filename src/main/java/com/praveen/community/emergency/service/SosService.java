package com.praveen.community.emergency.service;

import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.entity.UserRole;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.emergency.dto.SosRequestDto;
import com.praveen.community.emergency.entity.SosRequest;
import com.praveen.community.emergency.repository.SosRequestRepository;
import com.praveen.community.entity.AuditLog;
import com.praveen.community.notification.entity.Notification;
import com.praveen.community.notification.repository.NotificationRepository;
import com.praveen.community.repository.AuditLogRepository;
import com.praveen.community.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SosService {
    private final SosRequestRepository requests;
    private final AuditLogRepository audits;
    private final NotificationRepository notifications;
    private final UserAccountRepository users;
    private final VillaRepository villas;

    @Transactional
    public SosRequest activate(UUID user, SosRequestDto r) {
        UUID tenant = TenantContext.requireTenantId();
        Instant now = Instant.now();
        if (requests.countByTenantIdAndRequestedByAndCreatedAtAfter(tenant, user, now.minusSeconds(60)) > 0) {
            throw new IllegalArgumentException("SOS may only be activated once per minute");
        }
        SosRequest s = new SosRequest();
        s.setTenantId(tenant);
        s.setRequestedBy(user);
        s.setMessage(r.getMessage() == null || r.getMessage().trim().isEmpty()
                ? "Emergency assistance requested"
                : r.getMessage().trim());
        s.setCreatedAt(now);
        s = requests.save(s);

        final String message = s.getMessage();
        AuditLog a = new AuditLog();
        a.setTenantId(tenant);
        a.setActorUserId(user);
        a.setAction("SOS_ACTIVATED");
        a.setResourceType("SOS_REQUEST");
        a.setResourceId(s.getId().toString());
        audits.save(a);

        users.findByTenantIdAndEnabledTrue(tenant).stream()
                .filter(u -> u.getRole() == UserRole.SECURITY
                        || u.getRole() == UserRole.COMMUNITY_ADMIN
                        || u.getRole() == UserRole.SUPER_ADMIN)
                .forEach(u -> {
                    Notification n = new Notification();
                    n.setTenantId(tenant);
                    n.setUserId(u.getId());
                    n.setTitle("Emergency SOS");
                    n.setMessage(message);
                    n.setCreatedAt(now);
                    notifications.save(n);
                });
        return s;
    }

    public List<Map<String, Object>> listCommunitySos() {
        UUID tenant = TenantContext.requireTenantId();
        Map<UUID, UserAccount> userMap = users.findByTenantIdOrderByFullNameAsc(tenant).stream()
                .collect(Collectors.toMap(UserAccount::getId, u -> u, (a, b) -> a));
        Map<UUID, String> villaMap = villas.findByTenantIdOrderByVillaNumberAsc(tenant).stream()
                .collect(Collectors.toMap(Villa::getId, Villa::getVillaNumber, (a, b) -> a));

        return requests.findByTenantIdOrderByCreatedAtDesc(tenant).stream()
                .map(s -> {
                    UserAccount u = userMap.get(s.getRequestedBy());
                    String requesterName = u != null ? u.getFullName() : "Resident";
                    String villaNumber = (u != null && u.getVillaId() != null)
                            ? villaMap.getOrDefault(u.getVillaId(), "") : "";
                    return Map.<String, Object>of(
                            "id", s.getId(),
                            "requestedBy", s.getRequestedBy(),
                            "requesterName", requesterName,
                            "villaNumber", villaNumber,
                            "message", s.getMessage(),
                            "createdAt", s.getCreatedAt()
                    );
                })
                .collect(Collectors.toList());
    }
}
