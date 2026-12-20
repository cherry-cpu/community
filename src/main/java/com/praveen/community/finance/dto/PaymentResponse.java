package com.praveen.community.finance.dto;
import com.praveen.community.finance.entity.PaymentStatus;
import lombok.AllArgsConstructor; import lombok.Getter;
import java.math.BigDecimal; import java.util.UUID;
@Getter @AllArgsConstructor public class PaymentResponse {
    private UUID id; private BigDecimal amount; private PaymentStatus status; private String providerReference; private String receiptNumber;
}
