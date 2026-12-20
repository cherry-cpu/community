package com.praveen.community.finance.entity;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "payment_transactions", uniqueConstraints = @UniqueConstraint(
        name = "uk_payment_idempotency", columnNames = {"tenant_id", "idempotency_key"}))
public class PaymentTransaction {
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    @Column(name = "tenant_id", nullable = false, updatable = false) private UUID tenantId;
    @Column(name = "user_id", nullable = false, updatable = false) private UUID userId;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal amount;
    @Column(name = "idempotency_key", nullable = false, length = 100) private String idempotencyKey;
    @Column(name = "provider_reference", length = 200) private String providerReference;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private PaymentStatus status;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "payable_type", length = 30) private String payableType;
    @Column(name = "payable_id") private UUID payableId;
    @Column(name = "receipt_number", length = 80, unique = true) private String receiptNumber;
    @Column(name = "callback_processed_at") private Instant callbackProcessedAt;
}
