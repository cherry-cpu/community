package com.praveen.community.notification.dto;

import com.praveen.community.notification.entity.NoticeCategory;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Notice creation request.
 */
@Getter
@Setter
public class NoticeRequest {
    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    @Size(max = 4000)
    private String message;

    @NotNull
    private NoticeCategory category;
}
