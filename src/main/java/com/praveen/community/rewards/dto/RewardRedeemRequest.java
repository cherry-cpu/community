package com.praveen.community.rewards.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*;
@Getter @Setter public class RewardRedeemRequest { @NotNull private java.util.UUID catalogItemId; @NotBlank @Size(max=160) private String idempotencyKey; }
