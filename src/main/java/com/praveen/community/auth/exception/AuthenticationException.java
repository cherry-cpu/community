package com.praveen.community.auth.exception;

/**
 * Raised when authentication credentials or a refresh token are invalid.
 */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException() {
        super("Authentication failed");
    }
}
