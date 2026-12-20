package com.praveen.community.entity;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name="audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy=GenerationType.AUTO)
    private UUID id;

    @Column(name="tenant_id", nullable=false, updatable=false)
    private UUID tenantId;

    @Column(name="actor_user_id", nullable=false, updatable=false)
    private UUID actorUserId;

    @Column(name="action", nullable=false, length=100, updatable=false)
    private String action;

    @Column(name="resource_type", nullable=false, length=100, updatable=false)
    private String resourceType;

    @Column(name="resource_id", nullable=false, length=255, updatable=false)
    private String resourceId;

    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt = Instant.now();
}
