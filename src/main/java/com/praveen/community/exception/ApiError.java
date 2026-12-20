package com.praveen.community.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

/**
 * Standard error response returned by the API.
 */
@Getter
@AllArgsConstructor
public class ApiError {
    private final Instant timestamp;
    private final int status;
    private final String code;
    private final String message;
    private final String path;
}
