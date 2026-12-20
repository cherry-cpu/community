package com.praveen.community.event.repository;
import com.praveen.community.event.entity.EventContribution; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface EventContributionRepository extends JpaRepository<EventContribution,UUID>{List<EventContribution> findByTenantIdAndEventId(UUID tenantId,UUID eventId); List<EventContribution> findByTenantIdAndCreatedAtBetween(UUID tenantId,java.time.Instant from,java.time.Instant to);}
