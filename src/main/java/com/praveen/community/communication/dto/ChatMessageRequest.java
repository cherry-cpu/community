package com.praveen.community.communication.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*;
@Getter @Setter public class ChatMessageRequest { @NotBlank @Size(max=2000) private String content; }
