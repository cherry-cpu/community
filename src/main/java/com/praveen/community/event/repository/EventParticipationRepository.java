package com.praveen.community.event.repository;

import com.praveen.community.event.entity.EventParticipation;
import com.praveen.community.event.entity.EventParticipationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventParticipationRepository extends JpaRepository<EventParticipation, UUID> {
    Optional<EventParticipation> findByTenantIdAndEventIdAndResidentIdAndType(UUID t, UUID e, UUID r, EventParticipationType type);

    List<EventParticipation> findByTenantIdAndEventIdOrderByCreatedAtAsc(UUID tenantId, UUID eventId);
}
