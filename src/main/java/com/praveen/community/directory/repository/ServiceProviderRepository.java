package com.praveen.community.directory.repository;

import com.praveen.community.directory.entity.ServiceProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, UUID> {
    List<ServiceProvider> findByTenantIdAndApprovedTrueOrderByRatingDesc(UUID tenantId);

    List<ServiceProvider> findByTenantIdAndCategoryIgnoreCaseAndApprovedTrueOrderByRatingDesc(UUID tenantId, String category);

    List<ServiceProvider> findByTenantIdAndOwnerIdOrderByNameAsc(UUID tenantId, UUID ownerId);

    List<ServiceProvider> findByTenantIdAndApprovedFalseOrderByCreatedAtDesc(UUID tenantId);
}
