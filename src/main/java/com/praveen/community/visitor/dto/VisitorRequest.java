package com.praveen.community.visitor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class VisitorRequest {
    @NotBlank
    @Size(max = 150)
    private String visitorName;

    private UUID villaId;

    @Size(max = 30)
    private String villaNumber;

    @Size(max = 200)
    private String apartmentDetails;

    @NotNull
    private Instant validFrom;

    @NotNull
    private Instant validUntil;
}
