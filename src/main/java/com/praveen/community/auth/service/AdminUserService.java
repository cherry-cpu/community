package com.praveen.community.auth.service;

import com.praveen.community.auth.dto.AdminUserRequest;
import com.praveen.community.auth.dto.AdminUserResponse;
import com.praveen.community.auth.dto.AdminUserUpdateRequest;
import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.entity.UserRole;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.entity.Community;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.community.repository.CommunityRepository;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.exception.ResourceNotFoundException;
import com.praveen.community.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Validated community-person management for Community Admins (tenant-scoped) and Super Admins.
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {
    private final UserAccountRepository userRepository;
    private final VillaRepository villaRepository;
    private final CommunityRepository communityRepository;
    private final PasswordEncoder passwordEncoder;

    public List<AdminUserResponse> listForCurrentTenant() {
        UUID tenantId = TenantContext.requireTenantId();
        String communityName = communityRepository.findById(tenantId).map(Community::getName).orElse(null);
        Map<UUID, String> villaMap = villaMap(tenantId);
        return userRepository.findByTenantIdOrderByFullNameAsc(tenantId).stream()
                .map(u -> toResponse(u, communityName, villaMap))
                .collect(Collectors.toList());
    }

    @Transactional
    public AdminUserResponse createForTenant(UUID tenantId, AdminUserRequest request, boolean actorIsSuperAdmin) {
        UserRole role = request.getRole() != null ? request.getRole() : UserRole.RESIDENT;
        if (!actorIsSuperAdmin && role == UserRole.SUPER_ADMIN) {
            throw new SecurityException("Only Super Admin can create Super Admin accounts");
        }
        String email = normalizeEmail(request.getEmail());
        String phone = normalizePhone(request.getPhoneNumber());
        validatePhoneDigits(phone);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        if (userRepository.existsByTenantIdAndPhoneNumber(tenantId, phone)) {
            throw new IllegalArgumentException("Mobile number already exists in this community");
        }

        UUID villaId = resolveVillaId(tenantId, request.getVillaId(), request.getVillaNumber());

        UserAccount account = new UserAccount();
        account.setTenantId(tenantId);
        account.setFullName(request.getFullName().trim());
        account.setEmail(email);
        account.setPhoneNumber(phone);
        account.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        account.setRole(role);
        account.setVillaId(villaId);
        account.setEnabled(true);

        UserAccount saved = userRepository.save(account);
        String communityName = communityRepository.findById(tenantId).map(Community::getName).orElse(null);
        return toResponse(saved, communityName, villaMap(tenantId));
    }

    @Transactional
    public AdminUserResponse updateInCurrentTenant(UUID actorId, UUID userId, AdminUserUpdateRequest request, boolean actorIsSuperAdmin) {
        UUID tenantId = TenantContext.requireTenantId();
        UserAccount existing = userRepository.findById(userId)
                .filter(u -> tenantId.equals(u.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found in this community"));

        if (!actorIsSuperAdmin && existing.getRole() == UserRole.SUPER_ADMIN) {
            throw new SecurityException("Only Super Admin can modify Super Admin accounts");
        }

        String email = normalizeEmail(request.getEmail());
        if (!existing.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        String phone = normalizePhone(request.getPhoneNumber());
        validatePhoneDigits(phone);
        userRepository.findFirstByTenantIdAndPhoneNumber(tenantId, phone)
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new IllegalArgumentException("Mobile number already exists in this community");
                });

        if (request.getRole() != null) {
            if (!actorIsSuperAdmin && request.getRole() == UserRole.SUPER_ADMIN) {
                throw new SecurityException("Only Super Admin can assign Super Admin role");
            }
            existing.setRole(request.getRole());
        }

        if (request.getVillaId() != null || (request.getVillaNumber() != null && !request.getVillaNumber().trim().isEmpty())) {
            existing.setVillaId(resolveVillaId(tenantId, request.getVillaId(), request.getVillaNumber()));
        } else if (request.getVillaNumber() != null && request.getVillaNumber().trim().isEmpty()) {
            existing.setVillaId(null);
        }

        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            existing.setPasswordHash(passwordEncoder.encode(request.getPassword().trim()));
        }

        if (request.getEnabled() != null) {
            if (!request.getEnabled() && actorId.equals(existing.getId())) {
                throw new IllegalArgumentException("You cannot disable your own account");
            }
            existing.setEnabled(request.getEnabled());
        }

        existing.setFullName(request.getFullName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phone);

        UserAccount saved = userRepository.save(existing);
        String communityName = communityRepository.findById(tenantId).map(Community::getName).orElse(null);
        return toResponse(saved, communityName, villaMap(tenantId));
    }

    @Transactional
    public AdminUserResponse setEnabledInCurrentTenant(UUID actorId, UUID userId, boolean enabled, boolean actorIsSuperAdmin) {
        UUID tenantId = TenantContext.requireTenantId();
        UserAccount existing = userRepository.findById(userId)
                .filter(u -> tenantId.equals(u.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found in this community"));
        if (!actorIsSuperAdmin && existing.getRole() == UserRole.SUPER_ADMIN) {
            throw new SecurityException("Only Super Admin can modify Super Admin accounts");
        }
        if (!enabled && actorId.equals(existing.getId())) {
            throw new IllegalArgumentException("You cannot disable your own account");
        }
        existing.setEnabled(enabled);
        UserAccount saved = userRepository.save(existing);
        String communityName = communityRepository.findById(tenantId).map(Community::getName).orElse(null);
        return toResponse(saved, communityName, villaMap(tenantId));
    }

    @Transactional
    public Villa createVillaInCurrentTenant(String villaNumber) {
        UUID tenantId = TenantContext.requireTenantId();
        String trimmed = villaNumber == null ? "" : villaNumber.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Villa number is required");
        }
        if (villaRepository.findByTenantIdAndVillaNumberIgnoreCase(tenantId, trimmed).isPresent()) {
            throw new IllegalArgumentException("Villa number already exists in this community");
        }
        Villa villa = new Villa();
        villa.setTenantId(tenantId);
        villa.setVillaNumber(trimmed);
        villa.setActive(true);
        return villaRepository.save(villa);
    }

    private UUID resolveVillaId(UUID tenantId, UUID villaId, String villaNumber) {
        if (villaId != null) {
            return villaRepository.findById(villaId)
                    .filter(v -> tenantId.equals(v.getTenantId()))
                    .orElseThrow(() -> new IllegalArgumentException("Villa not found in this community"))
                    .getId();
        }
        if (villaNumber != null && !villaNumber.trim().isEmpty()) {
            return villaRepository.findByTenantIdAndVillaNumberIgnoreCase(tenantId, villaNumber.trim())
                    .orElseThrow(() -> new IllegalArgumentException("Villa number not found in this community: " + villaNumber.trim()))
                    .getId();
        }
        return null;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        return phone == null ? "" : phone.trim().replaceAll("[\\s\\-()]", "");
    }

    private void validatePhoneDigits(String phone) {
        if (!phone.matches("^\\+?[0-9]{7,20}$")) {
            throw new IllegalArgumentException("Mobile number must contain 7 to 20 digits");
        }
    }

    private Map<UUID, String> villaMap(UUID tenantId) {
        return villaRepository.findByTenantIdOrderByVillaNumberAsc(tenantId).stream()
                .collect(Collectors.toMap(Villa::getId, Villa::getVillaNumber, (a, b) -> a));
    }

    public AdminUserResponse toResponse(UserAccount u, String communityName, Map<UUID, String> villaMap) {
        String villaNumber = u.getVillaId() != null ? villaMap.get(u.getVillaId()) : null;
        return new AdminUserResponse(
                u.getId(),
                u.getTenantId(),
                communityName,
                u.getFullName(),
                u.getEmail(),
                u.getPhoneNumber(),
                u.getVillaId(),
                villaNumber,
                u.getRole(),
                u.isEnabled()
        );
    }
}
