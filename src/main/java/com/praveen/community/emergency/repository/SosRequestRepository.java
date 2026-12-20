package com.praveen.community.emergency.repository;

import com.praveen.community.emergency.entity.SosRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SosRequestRepository extends JpaRepository<SosRequest, UUID> {
    long countByTenantIdAndRequestedByAndCreatedAtAfter(UUID tenantId, UUID requestedBy, Instant after);

    List<SosRequest> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
