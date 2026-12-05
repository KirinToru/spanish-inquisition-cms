package com.sic.common.error;

import org.springframework.http.HttpStatus;

import java.time.Instant;

/**
 * Flat error response payload designed for simple parsing by low-level clients such as HolyC.
 *
 * @brief Flat HTTP API error response record without nested objects or arrays.
 * @param timestamp ISO-8601 UTC timestamp of when the error occurred.
 * @param status Numeric HTTP status code.
 * @param error Standard HTTP status reason phrase.
 * @param message Concise human-readable error message.
 * @param path Request URI path where the error occurred.
 */
public record ApiError(
        String timestamp,
        int status,
        String error,
        String message,
        String path
) {

    /**
     * Factory helper creating a flat ApiError populated with the current UTC timestamp.
     *
     * @brief Build an ApiError from an HTTP status, message, and request path.
     * @param httpStatus HTTP status to report.
     * @param message Concise human-readable error message.
     * @param path Request URI path.
     * @return Populated ApiError instance.
     */
    public static ApiError of(HttpStatus httpStatus, String message, String path) {
        String safeMessage = (message == null || message.isBlank()) ? httpStatus.getReasonPhrase() : message;
        String safePath = (path == null) ? "" : path;
        return new ApiError(
                Instant.now().toString(),
                httpStatus.value(),
                httpStatus.getReasonPhrase(),
                safeMessage,
                safePath
        );
    }
}
