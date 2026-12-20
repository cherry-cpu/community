package com.praveen.community.bulk.dto;
import com.praveen.community.bulk.entity.BulkPurchaseStatus;
import lombok.AllArgsConstructor; import lombok.Getter; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Getter @AllArgsConstructor public class BulkPurchaseResponse { private UUID id; private String title; private String category; private BigDecimal unitPrice; private BigDecimal marketUnitPrice; private String unitName; private Instant deadline; private Instant deliveryDate; private BulkPurchaseStatus status; private BigDecimal totalQuantity; private BigDecimal totalAmount; private BigDecimal savings; }
