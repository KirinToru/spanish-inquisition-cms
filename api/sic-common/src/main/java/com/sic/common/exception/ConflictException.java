package com.sic.common.exception;

/**
 * Domain exception indicating a state or uniqueness conflict.
 *
 * @brief Exception mapped to HTTP 409 Conflict responses.
 */
public class ConflictException extends RuntimeException {

    /**
     * Creates a new conflict exception with a descriptive message.
     *
     * @brief Construct a ConflictException.
     * @param message Human-readable conflict description.
     */
    public ConflictException(String message) {
        super(message);
    }
}
