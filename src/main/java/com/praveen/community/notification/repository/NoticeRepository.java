package com.praveen.community.notification.repository;

import com.praveen.community.notification.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Tenant-scoped notice queries.
 */
public interface NoticeRepository extends JpaRepository<Notice, UUID> {
    List<Notice> findByTenantIdAndPublishedTrueOrderByCreatedAtDesc(UUID tenantId);
}
