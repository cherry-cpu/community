package com.praveen.community.finance.dto;
import lombok.Getter; import lombok.Setter;
import jakarta.validation.constraints.DecimalMin; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
@Getter @Setter public class PaymentRequest {
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    @NotBlank private String idempotencyKey;
    private String payableType;
    private UUID payableId;
}
