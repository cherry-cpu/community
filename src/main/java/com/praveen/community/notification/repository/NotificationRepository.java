package com.praveen.community.notification.repository;

import com.praveen.community.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * User and tenant-scoped notification queries.
 */
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByTenantIdAndUserIdOrderByCreatedAtDesc(UUID tenantId, UUID userId);
}
