package com.praveen.community.finance.entity;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter @Setter @Entity @Table(name = "maintenance_bills")
public class MaintenanceBill {
    @Id @GeneratedValue(strategy = GenerationType.AUTO) private UUID id;
    @Column(name = "tenant_id", nullable = false, updatable = false) private UUID tenantId;
    @Column(name = "villa_id", nullable = false) private UUID villaId;
    @Column(name = "resident_id", nullable = false) private UUID residentId;
    @Column(name = "billing_period", nullable = false, length = 20) private String billingPeriod;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal amount;
    @Column(name = "water_charge", nullable = false, precision = 18, scale = 2) private BigDecimal waterCharge;
    @Column(name = "electricity_charge", nullable = false, precision = 18, scale = 2) private BigDecimal electricityCharge;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal penalty;
    @Column(name = "due_date", nullable = false) private LocalDate dueDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private PaymentStatus status;
}
