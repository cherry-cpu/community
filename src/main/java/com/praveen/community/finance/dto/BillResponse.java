package com.praveen.community.finance.dto;
import com.praveen.community.finance.entity.PaymentStatus;
import lombok.AllArgsConstructor; import lombok.Getter;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.UUID;
@Getter @AllArgsConstructor public class BillResponse {
    private UUID id; private String billingPeriod; private BigDecimal amount; private BigDecimal waterCharge;
    private BigDecimal electricityCharge; private BigDecimal penalty; private LocalDate dueDate; private PaymentStatus status;
}
