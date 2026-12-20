package com.praveen.community.event.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*; import java.math.BigDecimal;
@Getter @Setter public class EventExpenseRequest { @NotBlank @Size(max=200) private String description; @NotNull @DecimalMin("0.01") private BigDecimal amount; }
