package com.praveen.community.marketplace.repository;

import com.praveen.community.marketplace.entity.VendorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VendorProfileRepository extends JpaRepository<VendorProfile, UUID> {
    List<VendorProfile> findByTenantIdAndApprovedTrueOrderByNameAsc(UUID tenantId);

    List<VendorProfile> findByTenantIdAndOwnerIdOrderByNameAsc(UUID tenantId, UUID ownerId);

    List<VendorProfile> findByTenantIdAndApprovedFalseOrderByCreatedAtDesc(UUID tenantId);
}
