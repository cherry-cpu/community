package com.praveen.community.complaint.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*;
@Getter @Setter public class ComplaintRequest { @NotBlank @Size(max=60) private String category; @NotBlank @Size(max=4000) private String description; }
