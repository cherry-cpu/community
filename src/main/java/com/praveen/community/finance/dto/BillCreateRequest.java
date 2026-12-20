package com.praveen.community.finance.dto;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter @Setter
public class BillCreateRequest {
    @NotNull private UUID villaId;
    @NotNull private UUID residentId;
    @NotBlank @Size(max = 20) private String billingPeriod;
    @NotNull @DecimalMin("0.00") private BigDecimal amount;
    @NotNull @DecimalMin("0.00") private BigDecimal waterCharge;
    @NotNull @DecimalMin("0.00") private BigDecimal electricityCharge;
    @NotNull @DecimalMin("0.00") private BigDecimal penalty;
    @NotNull private LocalDate dueDate;
}
