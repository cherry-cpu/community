package com.praveen.community.finance.dto;

import com.praveen.community.finance.entity.PaymentStatus;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter
public class PaymentCallbackRequest {
    @NotNull private UUID transactionId;
    @NotBlank private String providerReference;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    @NotNull private PaymentStatus status;
    @NotBlank private String signature;
}
