package com.praveen.community.emergency.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.Size;
@Getter @Setter public class SosRequestDto { @Size(max=1000) private String message; }
