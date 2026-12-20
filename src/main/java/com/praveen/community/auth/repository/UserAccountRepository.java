package com.praveen.community.auth.repository;

import com.praveen.community.auth.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Tenant-aware account lookup repository.
 */
public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    Optional<UserAccount> findByTenantIdAndEmailIgnoreCase(UUID tenantId, String email);
    Optional<UserAccount> findFirstByTenantIdAndPhoneNumber(UUID tenantId, String phoneNumber);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByTenantIdAndPhoneNumber(UUID tenantId, String phoneNumber);
    List<UserAccount> findByTenantIdAndEnabledTrue(UUID tenantId);
    List<UserAccount> findByTenantIdOrderByFullNameAsc(UUID tenantId);
    List<UserAccount> findByTenantIdAndVillaIdOrderByFullNameAsc(UUID tenantId, UUID villaId);
    List<UserAccount> findAllByOrderByFullNameAsc();
}
