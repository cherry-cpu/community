package com.praveen.community.notification.controller;

import com.praveen.community.notification.dto.NoticeRequest;
import com.praveen.community.notification.dto.NoticeResponse;
import com.praveen.community.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.UUID;

/**
 * Administrative notice publishing endpoint.
 */
@RestController
@RequestMapping("/api/admin/notices")
@RequiredArgsConstructor
public class NoticeAdminController {
    private final NotificationService notificationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMMUNITY_ADMIN')")
    public NoticeResponse publish(Authentication authentication,
                                  @Valid @RequestBody NoticeRequest request) {
        return notificationService.publishNotice(UUID.fromString(authentication.getName()), request);
    }
}
