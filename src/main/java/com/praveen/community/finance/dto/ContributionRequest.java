package com.praveen.community.finance.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate; import java.util.UUID;
@Getter @Setter public class ContributionRequest { @NotBlank @Size(max=200) private String title; @NotNull @DecimalMin("0.01") private BigDecimal amount; private LocalDate dueDate; private UUID villaId; private UUID residentId; }
