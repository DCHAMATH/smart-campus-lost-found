package com.smartcampus.lostfound.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown by services when a request cannot be completed.
 * GlobalExceptionHandler turns it into a JSON response like {"error": "..."} with the given HTTP status.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ApiException notFound(String what) {
        return new ApiException(HttpStatus.NOT_FOUND, what + " not found");
    }

    public static ApiException forbidden() {
        return new ApiException(HttpStatus.FORBIDDEN, "You are not allowed to do this");
    }
}
