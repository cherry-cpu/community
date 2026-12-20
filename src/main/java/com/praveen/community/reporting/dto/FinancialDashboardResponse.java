package com.praveen.community.reporting.dto;
import lombok.AllArgsConstructor; import lombok.Getter; import java.math.BigDecimal; import java.time.LocalDate;
@Getter @AllArgsConstructor public class FinancialDashboardResponse {
 private LocalDate from; private LocalDate to; private BigDecimal income; private BigDecimal expenses; private BigDecimal dues; private BigDecimal collections; private BigDecimal eventSpending; private BigDecimal bulkPurchaseSavings;
}
