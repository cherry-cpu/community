package com.praveen.community.visitor.repository;

import com.praveen.community.visitor.entity.VisitorPass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VisitorPassRepository extends JpaRepository<VisitorPass, UUID> {
    List<VisitorPass> findByTenantIdAndResidentIdOrderByValidFromDesc(UUID tenantId, UUID residentId);

    List<VisitorPass> findByTenantIdOrderByValidFromDesc(UUID tenantId);

    Optional<VisitorPass> findByQrToken(String token);
}
