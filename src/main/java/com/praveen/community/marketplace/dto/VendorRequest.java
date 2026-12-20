package com.praveen.community.marketplace.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*;
@Getter @Setter public class VendorRequest { @NotBlank @Size(max=160) private String name; @NotBlank @Size(max=60) private String category; @NotBlank @Size(max=500) private String contact; }
