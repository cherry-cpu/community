package com.praveen.community.event.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.Instant;
@Getter @Setter public class EventRequest { @NotBlank @Size(max=160) private String title; @NotBlank @Size(max=4000) private String description; @NotNull private Instant startsAt; @NotNull private Instant endsAt; @NotNull @DecimalMin("0.00") private BigDecimal budget; }
