package com.praveen.community.finance.entity;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter @Setter @Entity @Table(name = "contributions")
public class Contribution {
    @Id @GeneratedValue(strategy = GenerationType.AUTO) private UUID id;
    @Column(name = "tenant_id", nullable = false, updatable = false) private UUID tenantId;
    @Column(name = "created_by", nullable = false) private UUID createdBy;
    @Column(name = "villa_id") private UUID villaId;
    @Column(name = "resident_id") private UUID residentId;
    @Column(nullable = false, length = 200) private String title;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal amount;
    @Column(name = "due_date") private java.time.LocalDate dueDate;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private PaymentStatus status;
}
