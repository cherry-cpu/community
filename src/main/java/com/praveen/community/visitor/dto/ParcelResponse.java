package com.praveen.community.visitor.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class ParcelResponse {
    private UUID id;
    private String courierName;
    private String trackingReference;
    private String status;
    private Instant receivedAt;
    private Instant collectedAt;
    private UUID residentId;
    private String residentName;
    private String villaNumber;

    public ParcelResponse(UUID id, String courierName, String trackingReference, String status,
                          Instant receivedAt, Instant collectedAt) {
        this(id, courierName, trackingReference, status, receivedAt, collectedAt, null, null, null);
    }
}
