package com.praveen.community.bulk.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.Instant;
@Getter @Setter public class BulkPurchaseRequest {
 @NotBlank @Size(max=120) private String title; @NotBlank @Size(max=60) private String category;
 @NotNull @DecimalMin("0.001") private BigDecimal unitPrice; @NotNull @DecimalMin("0.001") private BigDecimal marketUnitPrice;
 @NotBlank @Size(max=30) private String unitName; @NotNull private Instant deadline; private Instant deliveryDate; @Size(max=1000) private String vendorDetails;
}
