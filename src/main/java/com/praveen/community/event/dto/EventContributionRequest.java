package com.praveen.community.event.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.DecimalMin; import jakarta.validation.constraints.NotNull; import java.math.BigDecimal;
@Getter @Setter public class EventContributionRequest { @NotNull @DecimalMin("0.01") private BigDecimal amount; }
