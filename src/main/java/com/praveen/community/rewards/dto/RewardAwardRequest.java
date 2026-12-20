package com.praveen.community.rewards.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*;
@Getter @Setter public class RewardAwardRequest { @NotNull private java.util.UUID userId; @Min(1) @Max(1000000) private int points; @NotBlank @Size(max=60) private String sourceType; @NotBlank @Size(max=160) private String sourceKey; @NotBlank @Size(max=200) private String description; }
