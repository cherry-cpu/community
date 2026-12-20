package com.praveen.community.notification.service;

import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.exception.ResourceNotFoundException;
import com.praveen.community.notification.dto.DeviceTokenRequest;
import com.praveen.community.notification.dto.NoticeRequest;
import com.praveen.community.notification.dto.NoticeResponse;
import com.praveen.community.notification.dto.NotificationResponse;
import com.praveen.community.notification.entity.DeviceToken;
import com.praveen.community.notification.entity.Notice;
import com.praveen.community.notification.entity.Notification;
import com.praveen.community.notification.repository.DeviceTokenRepository;
import com.praveen.community.notification.repository.NoticeRepository;
import com.praveen.community.notification.repository.NotificationRepository;
import com.praveen.community.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Notice publishing and user notification operations.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NoticeRepository noticeRepository;
    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final UserAccountRepository userRepository;
    private final NotificationGateway notificationGateway;

    public List<NoticeResponse> getPublishedNotices() {
        return noticeRepository.findByTenantIdAndPublishedTrueOrderByCreatedAtDesc(TenantContext.requireTenantId())
                .stream().map(this::toNotice).collect(Collectors.toList());
    }

    @Transactional
    public NoticeResponse publishNotice(UUID userId, NoticeRequest request) {
        UserAccount user = findUser(userId);
        Notice notice = new Notice();
        notice.setTenantId(TenantContext.requireTenantId());
        notice.setCreatedBy(user.getId());
        notice.setTitle(request.getTitle());
        notice.setMessage(request.getMessage());
        notice.setCategory(request.getCategory());
        notice.setPublished(true);
        notice.setCreatedAt(Instant.now());
        Notice saved = noticeRepository.save(notice);
        return toNotice(saved);
    }

    public List<NotificationResponse> getNotifications(UUID userId) {
        verifyUser(userId);
        return notificationRepository.findByTenantIdAndUserIdOrderByCreatedAtDesc(
                        TenantContext.requireTenantId(), userId)
                .stream().map(this::toNotification).collect(Collectors.toList());
    }

    @Transactional
    public NotificationResponse markRead(UUID userId, UUID notificationId) {
        verifyUser(userId);
        Notification notification = notificationRepository.findById(notificationId)
                .filter(item -> TenantContext.requireTenantId().equals(item.getTenantId()))
                .filter(item -> userId.equals(item.getUserId()))
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (notification.getReadAt() == null) {
            notification.setReadAt(Instant.now());
            notification = notificationRepository.save(notification);
        }
        return toNotification(notification);
    }

    @Transactional
    public void registerDeviceToken(UUID userId, DeviceTokenRequest request) {
        verifyUser(userId);
        DeviceToken token = deviceTokenRepository.findById(request.getToken()).orElseGet(DeviceToken::new);
        token.setToken(request.getToken());
        token.setTenantId(TenantContext.requireTenantId());
        token.setUserId(userId);
        token.setUpdatedAt(Instant.now());
        deviceTokenRepository.save(token);
    }

    public void deliver(Notification notification) {
        notificationGateway.deliver(notification);
    }

    private UserAccount findUser(UUID userId) {
        return userRepository.findById(userId)
                .filter(user -> TenantContext.requireTenantId().equals(user.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void verifyUser(UUID userId) {
        findUser(userId);
    }

    private NoticeResponse toNotice(Notice notice) {
        return new NoticeResponse(notice.getId(), notice.getTitle(), notice.getMessage(),
                notice.getCategory(), notice.getCreatedAt());
    }

    private NotificationResponse toNotification(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getTitle(),
                notification.getMessage(), notification.getReadAt() != null, notification.getCreatedAt());
    }
}
