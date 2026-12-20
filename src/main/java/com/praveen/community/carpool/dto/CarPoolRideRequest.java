package com.praveen.community.carpool.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*; import java.time.Instant;
@Getter @Setter public class CarPoolRideRequest { @NotBlank @Size(max=160) private String origin; @NotBlank @Size(max=160) private String destination; @NotNull @Future private Instant departureAt; @Min(1) @Max(20) private int seatCapacity; }
