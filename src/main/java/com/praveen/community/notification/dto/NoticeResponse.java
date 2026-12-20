package com.praveen.community.notification.dto;

import com.praveen.community.notification.entity.NoticeCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Published notice response.
 */
@Getter
@AllArgsConstructor
public class NoticeResponse {
    private final UUID id;
    private final String title;
    private final String message;
    private final NoticeCategory category;
    private final Instant createdAt;
}
