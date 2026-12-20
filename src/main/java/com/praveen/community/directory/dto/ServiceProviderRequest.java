package com.praveen.community.directory.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*;
@Getter @Setter public class ServiceProviderRequest { @NotBlank @Size(max=160) private String name; @NotBlank @Size(max=80) private String category; @NotBlank @Size(max=500) private String contact; }
