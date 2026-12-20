package com.praveen.community.event.dto;

import com.praveen.community.event.entity.EventParticipationType;
import com.praveen.community.event.entity.EventStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class EventResponse {
    private UUID id;
    private String title;
    private String description;
    private Instant startsAt;
    private Instant endsAt;
    private BigDecimal budget;
    private EventStatus status;
    private BigDecimal collected;
    private BigDecimal pending;
    private BigDecimal spent;
    private BigDecimal remaining;
    private int attendeeCount;
    private int volunteerCount;
    private List<ParticipantDetail> participants;

    public EventResponse(UUID id, String title, String description, Instant startsAt, Instant endsAt,
                         BigDecimal budget, EventStatus status, BigDecimal collected, BigDecimal pending,
                         BigDecimal spent, BigDecimal remaining) {
        this(id, title, description, startsAt, endsAt, budget, status, collected, pending, spent, remaining,
                0, 0, List.of());
    }

    @Getter
    @AllArgsConstructor
    public static class ParticipantDetail {
        private UUID residentId;
        private String fullName;
        private String villaNumber;
        private EventParticipationType type;
        private Instant joinedAt;
    }
}
