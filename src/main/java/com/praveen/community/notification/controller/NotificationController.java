package com.praveen.community.notification.controller;

import com.praveen.community.notification.dto.DeviceTokenRequest;
import com.praveen.community.notification.dto.NoticeResponse;
import com.praveen.community.notification.dto.NotificationResponse;
import com.praveen.community.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

/**
 * Resident notice and notification endpoints.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/notices")
    public List<NoticeResponse> notices() {
        return notificationService.getPublishedNotices();
    }

    @GetMapping
    public List<NotificationResponse> notifications(Authentication authentication) {
        return notificationService.getNotifications(currentUserId(authentication));
    }

    @PutMapping("/{notificationId}/read")
    public NotificationResponse markRead(Authentication authentication,
                                          @PathVariable UUID notificationId) {
        return notificationService.markRead(currentUserId(authentication), notificationId);
    }

    @PostMapping("/device-tokens")
    public void registerDeviceToken(Authentication authentication,
                                    @Valid @RequestBody DeviceTokenRequest request) {
        notificationService.registerDeviceToken(currentUserId(authentication), request);
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
