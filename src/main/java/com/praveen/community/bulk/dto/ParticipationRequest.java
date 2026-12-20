package com.praveen.community.bulk.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.DecimalMin; import jakarta.validation.constraints.NotNull; import java.math.BigDecimal;
@Getter @Setter public class ParticipationRequest { @NotNull @DecimalMin("0.001") private BigDecimal quantity; }
