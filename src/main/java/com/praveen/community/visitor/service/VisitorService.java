package com.praveen.community.visitor.service;

import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.entity.AuditLog;
import com.praveen.community.exception.ResourceNotFoundException;
import com.praveen.community.notification.entity.Notification;
import com.praveen.community.notification.repository.NotificationRepository;
import com.praveen.community.repository.AuditLogRepository;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.visitor.dto.ParcelRequest;
import com.praveen.community.visitor.dto.ParcelResponse;
import com.praveen.community.visitor.dto.VisitorRequest;
import com.praveen.community.visitor.dto.VisitorResponse;
import com.praveen.community.visitor.dto.WatchmanVisitorRequest;
import com.praveen.community.visitor.entity.Parcel;
import com.praveen.community.visitor.entity.ParcelStatus;
import com.praveen.community.visitor.entity.ParcelStatusEvent;
import com.praveen.community.visitor.entity.VisitorPass;
import com.praveen.community.visitor.entity.VisitorStatus;
import com.praveen.community.visitor.repository.ParcelRepository;
import com.praveen.community.visitor.repository.ParcelStatusEventRepository;
import com.praveen.community.visitor.repository.VisitorPassRepository;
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
public class VisitorService {
    private final VisitorPassRepository visitors;
    private final ParcelRepository parcels;
    private final ParcelStatusEventRepository parcelEvents;
    private final AuditLogRepository audits;
    private final UserAccountRepository users;
    private final VillaRepository villas;
    private final NotificationRepository notifications;

    @Transactional
    public VisitorResponse create(UUID user, VisitorRequest r) {
        if (!r.getValidUntil().isAfter(r.getValidFrom())) {
            throw new IllegalArgumentException("validUntil must be after validFrom");
        }
        UUID tenantId = TenantContext.requireTenantId();
        boolean hasVillaInput = r.getVillaId() != null
                || (r.getVillaNumber() != null && !r.getVillaNumber().trim().isEmpty());

        UUID ownerId = hasVillaInput
                ? resolveTargetResident(tenantId, null, r.getVillaId(), r.getVillaNumber(), user)
                : user;
        String resolvedVilla = resolveVillaNumber(tenantId, ownerId, r.getVillaId(), r.getVillaNumber());
        String aptDetails = trimToNull(r.getApartmentDetails());
        if ((resolvedVilla == null || resolvedVilla.isEmpty()) && aptDetails == null) {
            throw new IllegalArgumentException("Villa or apartment details are required");
        }

        VisitorPass p = new VisitorPass();
        p.setTenantId(tenantId);
        p.setResidentId(ownerId);
        p.setVisitorName(r.getVisitorName().trim());
        p.setVillaNumber(resolvedVilla);
        p.setApartmentDetails(aptDetails);
        p.setValidFrom(r.getValidFrom());
        p.setValidUntil(r.getValidUntil());
        p.setQrToken(UUID.randomUUID().toString());
        p.setStatus(VisitorStatus.PENDING);
        p.setCreatedAt(Instant.now());
        VisitorPass saved = visitors.save(p);

        notifyOwners(tenantId, ownerId, saved);
        return enrichVisitor(saved);
    }

    public List<VisitorResponse> list(UUID user, boolean communityWide, String villaNumber) {
        UUID tenantId = TenantContext.requireTenantId();
        List<VisitorPass> list = communityWide
                ? visitors.findByTenantIdOrderByValidFromDesc(tenantId)
                : visitors.findByTenantIdAndResidentIdOrderByValidFromDesc(tenantId, user);
        Map<UUID, UserAccount> userMap = userMap(tenantId);
        Map<UUID, String> villaMap = villaMap(tenantId);
        return list.stream()
                .map(p -> toVisitorResponse(p, userMap, villaMap))
                .filter(v -> matchesVillaFilter(v.getVillaNumber(), villaNumber))
                .collect(Collectors.toList());
    }

    @Transactional
    public VisitorResponse approve(UUID ownerActor, UUID id) {
        VisitorPass p = ownedByVillaOrResident(ownerActor, id);
        if (p.getStatus() != VisitorStatus.PENDING) {
            throw new IllegalArgumentException("Only pending visitor passes can be confirmed");
        }
        p.setStatus(VisitorStatus.APPROVED);
        p.setApprovedAt(Instant.now());
        audit(ownerActor, "VISITOR_APPROVED", p.getId());
        return enrichVisitor(visitors.save(p));
    }

    @Transactional
    public VisitorResponse reject(UUID ownerActor, UUID id) {
        VisitorPass p = ownedByVillaOrResident(ownerActor, id);
        if (p.getStatus() != VisitorStatus.PENDING) {
            throw new IllegalArgumentException("Only pending visitor passes can be rejected");
        }
        p.setStatus(VisitorStatus.REJECTED);
        p.setRevokedAt(Instant.now());
        audit(ownerActor, "VISITOR_REJECTED", p.getId());
        return enrichVisitor(visitors.save(p));
    }

    @Transactional
    public VisitorResponse revoke(UUID actor, UUID id, boolean adminOrOwner) {
        VisitorPass p = adminOrOwner ? ownedByVillaOrResidentOrAdmin(actor, id, true) : ownedByVillaOrResident(actor, id);
        if (p.getStatus() == VisitorStatus.USED) {
            throw new IllegalArgumentException("Used visitor passes cannot be revoked");
        }
        p.setStatus(VisitorStatus.REVOKED);
        p.setRevokedAt(Instant.now());
        audit(actor, "VISITOR_REVOKED", p.getId());
        return enrichVisitor(visitors.save(p));
    }

    @Transactional
    public VisitorResponse scan(UUID actor, String token) {
        UUID tenantId = TenantContext.requireTenantId();
        VisitorPass p = visitors.findByQrToken(token)
                .filter(v -> tenantId.equals(v.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("Visitor pass not found"));
        Instant now = Instant.now();
        if (!now.isBefore(p.getValidUntil())) {
            p.setStatus(VisitorStatus.EXPIRED);
            visitors.save(p);
            audit(actor, "VISITOR_SCAN_REJECTED_EXPIRED", p.getId());
            throw new IllegalArgumentException("Visitor pass expired");
        }
        if (now.isBefore(p.getValidFrom())) {
            throw new IllegalArgumentException("Visitor pass is not active");
        }
        if (p.getStatus() == VisitorStatus.PENDING) {
            audit(actor, "VISITOR_SCAN_REJECTED_PENDING", p.getId());
            throw new IllegalArgumentException("Visitor pass is awaiting owner confirmation");
        }
        if (p.getStatus() != VisitorStatus.APPROVED) {
            audit(actor, "VISITOR_SCAN_REJECTED_" + p.getStatus(), p.getId());
            throw new IllegalArgumentException("Visitor pass is not approved");
        }
        p.setStatus(VisitorStatus.USED);
        p.setUsedAt(now);
        audit(actor, "VISITOR_SCAN_ACCEPTED", p.getId());
        return enrichVisitor(visitors.save(p));
    }

    @Transactional
    public VisitorResponse watchmanRequest(UUID watchman, WatchmanVisitorRequest r) {
        UUID tenantId = TenantContext.requireTenantId();
        UUID targetResidentId = resolveTargetResident(tenantId, r.getResidentId(), r.getVillaId(), r.getVillaNumber(), null);
        String resolvedVilla = resolveVillaNumber(tenantId, targetResidentId, r.getVillaId(), r.getVillaNumber());
        String aptDetails = trimToNull(r.getApartmentDetails());
        if ((resolvedVilla == null || resolvedVilla.isEmpty()) && aptDetails == null) {
            throw new IllegalArgumentException("Villa or apartment details are required");
        }

        VisitorPass p = new VisitorPass();
        p.setTenantId(tenantId);
        p.setResidentId(targetResidentId);
        p.setVisitorName(r.getVisitorName().trim());
        p.setVillaNumber(resolvedVilla);
        p.setApartmentDetails(aptDetails);
        p.setValidFrom(Instant.now());
        p.setValidUntil(Instant.now().plusSeconds(3600));
        p.setQrToken(UUID.randomUUID().toString());
        p.setStatus(VisitorStatus.PENDING);
        p.setCreatedAt(Instant.now());
        VisitorPass saved = visitors.save(p);
        audit(watchman, "VISITOR_WATCHMAN_REQUESTED", saved.getId());
        notifyOwners(tenantId, targetResidentId, saved);
        return enrichVisitor(saved);
    }

    @Transactional
    public VisitorResponse clear(UUID watchman, UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        VisitorPass p = visitors.findById(id)
                .filter(v -> tenantId.equals(v.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("Visitor pass not found"));
        if (p.getStatus() == VisitorStatus.PENDING) {
            throw new IllegalArgumentException("Visitor pass is awaiting owner confirmation");
        }
        if (p.getStatus() != VisitorStatus.APPROVED && p.getStatus() != VisitorStatus.USED) {
            throw new IllegalArgumentException("Cannot allow/clear a visitor that hasn't been confirmed by owner");
        }
        p.setStatus(VisitorStatus.CLEARED);
        audit(watchman, "VISITOR_CLEARED", p.getId());
        return enrichVisitor(visitors.save(p));
    }

    @Transactional
    public ParcelResponse createParcel(UUID actor, ParcelRequest r, boolean staffOrSecurity) {
        UUID tenantId = TenantContext.requireTenantId();
        UUID targetResidentId = staffOrSecurity
                ? resolveTargetResident(tenantId, r.getResidentId(), r.getVillaId(), r.getVillaNumber(), actor)
                : actor;
        Parcel p = new Parcel();
        p.setTenantId(tenantId);
        p.setResidentId(targetResidentId);
        p.setCourierName(r.getCourierName().trim());
        p.setTrackingReference(r.getTrackingReference());
        p.setStatus(ParcelStatus.RECEIVED);
        p.setReceivedAt(Instant.now());
        p = parcels.save(p);
        recordParcelEvent(actor, p);
        return enrichParcel(p);
    }

    public List<ParcelResponse> listParcels(UUID user, boolean communityWide, String villaNumber) {
        UUID tenantId = TenantContext.requireTenantId();
        List<Parcel> list = communityWide
                ? parcels.findByTenantIdOrderByReceivedAtDesc(tenantId)
                : parcels.findByTenantIdAndResidentIdOrderByReceivedAtDesc(tenantId, user);
        Map<UUID, UserAccount> userMap = userMap(tenantId);
        Map<UUID, String> villaMap = villaMap(tenantId);
        return list.stream()
                .map(p -> toParcelResponse(p, userMap, villaMap))
                .filter(p -> matchesVillaFilter(p.getVillaNumber(), villaNumber))
                .collect(Collectors.toList());
    }

    @Transactional
    public ParcelResponse collectParcel(UUID actor, UUID id, boolean staffOrSecurity) {
        Parcel p = parcelOwned(actor, id, staffOrSecurity);
        if (p.getStatus() == ParcelStatus.COLLECTED) {
            return enrichParcel(p);
        }
        if (p.getStatus() != ParcelStatus.RECEIVED && p.getStatus() != ParcelStatus.READY_FOR_COLLECTION) {
            throw new IllegalArgumentException("Parcel cannot be collected");
        }
        p.setStatus(ParcelStatus.COLLECTED);
        p.setCollectedAt(Instant.now());
        p = parcels.save(p);
        recordParcelEvent(actor, p);
        return enrichParcel(p);
    }

    @Transactional
    public ParcelResponse markReady(UUID actor, UUID id) {
        Parcel p = parcelOwned(actor, id, true);
        if (p.getStatus() != ParcelStatus.RECEIVED) {
            throw new IllegalArgumentException("Only received parcels can be marked ready");
        }
        p.setStatus(ParcelStatus.READY_FOR_COLLECTION);
        p = parcels.save(p);
        recordParcelEvent(actor, p);
        return enrichParcel(p);
    }

    public List<Map<String, Object>> listHouseResidents() {
        UUID tenantId = TenantContext.requireTenantId();
        Map<UUID, String> villaMap = villaMap(tenantId);
        return users.findByTenantIdAndEnabledTrue(tenantId).stream()
                .map(u -> Map.<String, Object>of(
                        "residentId", u.getId(),
                        "fullName", u.getFullName(),
                        "role", u.getRole().name(),
                        "villaId", u.getVillaId() != null ? u.getVillaId() : "",
                        "villaNumber", u.getVillaId() != null ? villaMap.getOrDefault(u.getVillaId(), "") : ""
                ))
                .collect(Collectors.toList());
    }

    private void notifyOwners(UUID tenantId, UUID primaryOwnerId, VisitorPass pass) {
        String location = buildLocationText(pass.getVillaNumber(), pass.getApartmentDetails());
        UserAccount primaryOwner = users.findById(primaryOwnerId).orElse(null);
        List<UUID> recipientIds = (primaryOwner != null && primaryOwner.getVillaId() != null)
                ? users.findByTenantIdAndVillaIdOrderByFullNameAsc(tenantId, primaryOwner.getVillaId()).stream()
                        .map(UserAccount::getId)
                        .collect(Collectors.toList())
                : List.of(primaryOwnerId);
        if (recipientIds.isEmpty()) {
            recipientIds = List.of(primaryOwnerId);
        }
        Instant now = Instant.now();
        for (UUID recipientId : recipientIds) {
            Notification n = new Notification();
            n.setTenantId(tenantId);
            n.setUserId(recipientId);
            n.setTitle("Visitor approval required");
            n.setMessage(pass.getVisitorName() + " requested entry"
                    + (location.isEmpty() ? "" : " for " + location)
                    + ". Confirm in Visitors to allow.");
            n.setCreatedAt(now);
            notifications.save(n);
        }
    }

    private String buildLocationText(String villaNumber, String apartmentDetails) {
        if (villaNumber != null && !villaNumber.isBlank() && apartmentDetails != null && !apartmentDetails.isBlank()) {
            return "Villa/Apt " + villaNumber + " (" + apartmentDetails + ")";
        }
        if (villaNumber != null && !villaNumber.isBlank()) {
            return "Villa/Apt " + villaNumber;
        }
        return apartmentDetails != null ? apartmentDetails : "";
    }

    private String resolveVillaNumber(UUID tenantId, UUID ownerId, UUID villaId, String villaNumberInput) {
        if (villaNumberInput != null && !villaNumberInput.trim().isEmpty()) {
            return villaNumberInput.trim();
        }
        if (villaId != null) {
            return villas.findById(villaId).map(Villa::getVillaNumber).orElse(null);
        }
        UserAccount owner = users.findById(ownerId).orElse(null);
        if (owner != null && owner.getVillaId() != null) {
            return villas.findById(owner.getVillaId()).map(Villa::getVillaNumber).orElse(null);
        }
        return null;
    }

    private UUID resolveTargetResident(UUID tenantId, UUID residentId, UUID villaId, String villaNumber, UUID fallback) {
        if (residentId != null) {
            UserAccount resident = users.findById(residentId)
                    .filter(u -> tenantId.equals(u.getTenantId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Resident not found in this community"));
            return resident.getId();
        }
        UUID resolvedVillaId = villaId;
        if (resolvedVillaId == null && villaNumber != null && !villaNumber.trim().isEmpty()) {
            resolvedVillaId = villas.findByTenantIdAndVillaNumberIgnoreCase(tenantId, villaNumber.trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Villa not found in this community: " + villaNumber))
                    .getId();
        }
        if (resolvedVillaId != null) {
            return users.findByTenantIdAndVillaIdOrderByFullNameAsc(tenantId, resolvedVillaId).stream()
                    .findFirst()
                    .map(UserAccount::getId)
                    .orElseThrow(() -> new ResourceNotFoundException("No resident assigned to this house/villa"));
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalArgumentException("Resident or house/villa number is required");
    }

    private VisitorPass ownedByVillaOrResident(UUID actor, UUID id) {
        return ownedByVillaOrResidentOrAdmin(actor, id, false);
    }

    private VisitorPass ownedByVillaOrResidentOrAdmin(UUID actor, UUID id, boolean isAdmin) {
        VisitorPass p = visitors.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor pass not found"));
        if (!TenantContext.requireTenantId().equals(p.getTenantId())) {
            throw new ResourceNotFoundException("Visitor pass not found");
        }
        if (isAdmin || actor.equals(p.getResidentId())) {
            return p;
        }
        UserAccount owner = users.findById(p.getResidentId()).orElse(null);
        UserAccount actorAccount = users.findById(actor).orElse(null);
        if (owner != null && actorAccount != null
                && owner.getVillaId() != null
                && owner.getVillaId().equals(actorAccount.getVillaId())) {
            return p;
        }
        throw new SecurityException("Only the villa/apartment owner can confirm or reject this visitor");
    }

    private Parcel parcelOwned(UUID actor, UUID id, boolean staffOrSecurity) {
        Parcel p = parcels.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel not found"));
        if (!TenantContext.requireTenantId().equals(p.getTenantId())
                || (!staffOrSecurity && !actor.equals(p.getResidentId()))) {
            throw new ResourceNotFoundException("Parcel not found");
        }
        return p;
    }

    private void recordParcelEvent(UUID actor, Parcel p) {
        ParcelStatusEvent e = new ParcelStatusEvent();
        e.setTenantId(p.getTenantId());
        e.setParcelId(p.getId());
        e.setStatus(p.getStatus());
        e.setChangedBy(actor);
        e.setChangedAt(Instant.now());
        parcelEvents.save(e);
        audit(actor, "PARCEL_" + p.getStatus(), p.getId());
    }

    private void audit(UUID actor, String action, UUID resource) {
        AuditLog a = new AuditLog();
        a.setTenantId(TenantContext.requireTenantId());
        a.setActorUserId(actor);
        a.setAction(action);
        a.setResourceType("VISITOR_OR_PARCEL");
        a.setResourceId(resource.toString());
        audits.save(a);
    }

    private Map<UUID, UserAccount> userMap(UUID tenantId) {
        return users.findByTenantIdOrderByFullNameAsc(tenantId).stream()
                .collect(Collectors.toMap(UserAccount::getId, u -> u, (a, b) -> a));
    }

    private Map<UUID, String> villaMap(UUID tenantId) {
        return villas.findByTenantIdOrderByVillaNumberAsc(tenantId).stream()
                .collect(Collectors.toMap(Villa::getId, Villa::getVillaNumber, (a, b) -> a));
    }

    private boolean matchesVillaFilter(String actualVilla, String filter) {
        if (filter == null || filter.trim().isEmpty()) {
            return true;
        }
        return actualVilla != null && actualVilla.equalsIgnoreCase(filter.trim());
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }

    private ParcelResponse enrichParcel(Parcel p) {
        UUID tenantId = TenantContext.requireTenantId();
        return toParcelResponse(p, userMap(tenantId), villaMap(tenantId));
    }

    private VisitorResponse enrichVisitor(VisitorPass p) {
        UUID tenantId = TenantContext.requireTenantId();
        return toVisitorResponse(p, userMap(tenantId), villaMap(tenantId));
    }

    private ParcelResponse toParcelResponse(Parcel p, Map<UUID, UserAccount> userMap, Map<UUID, String> villaMap) {
        UserAccount resident = userMap.get(p.getResidentId());
        String residentName = resident != null ? resident.getFullName() : null;
        String villaNumber = (resident != null && resident.getVillaId() != null)
                ? villaMap.get(resident.getVillaId()) : null;
        return new ParcelResponse(p.getId(), p.getCourierName(), p.getTrackingReference(),
                p.getStatus().name(), p.getReceivedAt(), p.getCollectedAt(),
                p.getResidentId(), residentName, villaNumber);
    }

    private VisitorResponse toVisitorResponse(VisitorPass p, Map<UUID, UserAccount> userMap, Map<UUID, String> villaMap) {
        UserAccount resident = userMap.get(p.getResidentId());
        String residentName = resident != null ? resident.getFullName() : null;
        String villaNumber = p.getVillaNumber() != null && !p.getVillaNumber().isBlank()
                ? p.getVillaNumber()
                : ((resident != null && resident.getVillaId() != null) ? villaMap.get(resident.getVillaId()) : null);
        return new VisitorResponse(p.getId(), p.getVisitorName(), p.getValidFrom(), p.getValidUntil(),
                p.getQrToken(), p.getStatus(), p.getResidentId(), residentName, villaNumber, p.getApartmentDetails());
    }
}
