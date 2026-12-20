package com.praveen.community.visitor.entity;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "parcel_status_events")
public class ParcelStatusEvent {
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;
    @Column(name = "parcel_id", nullable = false, updatable = false)
    private UUID parcelId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private ParcelStatus status;
    @Column(name = "changed_by")
    private UUID changedBy;
    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt;
}
