package com.praveen.community.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * In-app notification response.
 */
@Getter
@AllArgsConstructor
public class NotificationResponse {
    private final UUID id;
    private final String title;
    private final String message;
    private final boolean read;
    private final Instant createdAt;
}
