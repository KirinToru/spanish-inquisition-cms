package com.sic.common.exception;

/**
 * Domain exception indicating invalid client input or malformed business arguments.
 *
 * @brief Exception mapped to HTTP 400 Bad Request responses.
 */
public class BadRequestException extends RuntimeException {

    /**
     * Creates a new bad-request exception with a descriptive message.
     *
     * @brief Construct a BadRequestException.
     * @param message Human-readable validation or request error description.
     */
    public BadRequestException(String message) {
        super(message);
    }
}
