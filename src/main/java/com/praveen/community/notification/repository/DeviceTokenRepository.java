package com.praveen.community.notification.repository;

import com.praveen.community.notification.entity.DeviceToken;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Firebase token persistence.
 */
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, String> {
}
