package com.praveen.community.finance.repository;
import com.praveen.community.finance.entity.Contribution; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID; import java.util.List;
public interface ContributionRepository extends JpaRepository<Contribution, UUID> {
    List<Contribution> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    List<Contribution> findByTenantIdAndCreatedAtBetween(UUID tenantId, java.time.Instant from, java.time.Instant to);
}
