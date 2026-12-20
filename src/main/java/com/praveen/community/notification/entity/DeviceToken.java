package com.praveen.community.notification.entity;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Firebase device token registered by a user.
 */
@Getter
@Setter
@Entity
@Table(name = "device_tokens")
public class DeviceToken {
    @Id
    @Column(name = "token", length = 500)
    private String token;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
