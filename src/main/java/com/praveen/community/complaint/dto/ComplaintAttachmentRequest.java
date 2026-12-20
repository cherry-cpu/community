package com.praveen.community.complaint.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*;
@Getter @Setter public class ComplaintAttachmentRequest {
 @NotBlank @Size(max=255) private String fileName;
 @NotBlank @Size(max=100) private String contentType;
 @Min(1) @Max(10485760) private long fileSize;
 @NotBlank @Size(max=500) private String storageKey;
}
