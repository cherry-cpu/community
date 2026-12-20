package com.praveen.community.finance.dto;
import com.praveen.community.finance.entity.PaymentStatus;
import lombok.AllArgsConstructor; import lombok.Getter; import java.math.BigDecimal; import java.time.Instant; import java.time.LocalDate; import java.util.UUID;
@Getter @AllArgsConstructor public class ContributionResponse { private UUID id; private String title; private BigDecimal amount; private LocalDate dueDate; private Instant createdAt; private PaymentStatus status; }
