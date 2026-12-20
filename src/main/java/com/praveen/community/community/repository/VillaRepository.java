package com.praveen.community.community.repository;

import com.praveen.community.community.entity.Villa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Tenant-scoped villa data access.
 */
public interface VillaRepository extends JpaRepository<Villa, UUID> {
    List<Villa> findByTenantIdOrderByVillaNumberAsc(UUID tenantId);
    Optional<Villa> findByTenantIdAndVillaNumberIgnoreCase(UUID tenantId, String villaNumber);
}
