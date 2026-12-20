package com.praveen.community.visitor.dto;

import com.praveen.community.visitor.entity.VisitorStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class VisitorResponse {
    private UUID id;
    private String visitorName;
    private Instant validFrom;
    private Instant validUntil;
    private String qrToken;
    private VisitorStatus status;
    private UUID residentId;
    private String residentName;
    private String villaNumber;
    private String apartmentDetails;

    public VisitorResponse(UUID id, String visitorName, Instant validFrom, Instant validUntil,
                           String qrToken, VisitorStatus status) {
        this(id, visitorName, validFrom, validUntil, qrToken, status, null, null, null, null);
    }
}
