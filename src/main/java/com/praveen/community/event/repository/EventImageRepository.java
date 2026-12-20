package com.praveen.community.event.repository;
import com.praveen.community.event.entity.EventImage; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface EventImageRepository extends JpaRepository<EventImage,UUID>{List<EventImage> findByTenantIdAndEventIdOrderByCreatedAtAsc(UUID tenantId,UUID eventId);}
