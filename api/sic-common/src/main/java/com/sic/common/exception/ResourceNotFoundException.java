package com.sic.common.exception;

/**
 * Domain exception indicating that a requested resource does not exist.
 *
 * @brief Exception mapped to HTTP 404 Not Found responses.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Creates a new not-found exception with a descriptive message.
     *
     * @brief Construct a ResourceNotFoundException.
     * @param message Human-readable error description.
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
