package com.praveen.community.notification.service;

import com.praveen.community.notification.entity.Notification;

/**
 * Provider boundary for push delivery.
 */
public interface NotificationGateway {
    void deliver(Notification notification);
}
