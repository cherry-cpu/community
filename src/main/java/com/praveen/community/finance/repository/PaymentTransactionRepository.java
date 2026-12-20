package com.praveen.community.finance.repository;
import com.praveen.community.finance.entity.PaymentTransaction; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; import java.util.UUID;
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, UUID> {
    Optional<PaymentTransaction> findByTenantIdAndIdempotencyKey(UUID tenantId, String key);
    java.util.List<PaymentTransaction> findByTenantIdAndCreatedAtBetween(UUID tenantId, java.time.Instant from, java.time.Instant to);
    java.util.List<PaymentTransaction> findByTenantIdAndUserIdOrderByCreatedAtDesc(UUID tenantId, UUID userId);
}
