package com.praveen.community.notification.service;

import com.praveen.community.notification.entity.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Safe development gateway; production Firebase delivery is configured separately.
 */
@Component
public class LoggingNotificationGateway implements NotificationGateway {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingNotificationGateway.class);

    @Override
    public void deliver(Notification notification) {
        LOGGER.info("Notification queued for tenant {} and user {}",
                notification.getTenantId(), notification.getUserId());
    }
}
