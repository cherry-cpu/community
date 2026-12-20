package com.praveen.community.community.entity;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/**
 * A villa within a community tenant.
 */
@Getter
@Setter
@Entity
@Table(name = "villas")
public class Villa {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "villa_number", nullable = false, length = 30)
    private String villaNumber;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
