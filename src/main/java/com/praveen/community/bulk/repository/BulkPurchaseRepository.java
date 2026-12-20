package com.praveen.community.bulk.repository;
import com.praveen.community.bulk.entity.BulkPurchase; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface BulkPurchaseRepository extends JpaRepository<BulkPurchase,UUID>{List<BulkPurchase> findByTenantIdOrderByCreatedAtDesc(UUID tenantId); List<BulkPurchase> findByTenantIdAndCreatedAtBetween(UUID tenantId,java.time.Instant from,java.time.Instant to);}
