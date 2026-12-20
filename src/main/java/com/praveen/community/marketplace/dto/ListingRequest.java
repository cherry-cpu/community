package com.praveen.community.marketplace.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*; import java.math.BigDecimal;
@Getter @Setter public class ListingRequest { @NotBlank @Size(max=160) private String title; @NotBlank @Size(max=4000) private String description; @NotBlank @Size(max=60) private String category; @NotNull @DecimalMin("0.00") private BigDecimal price; }
