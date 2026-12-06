package com.sic.common.error;

import com.sic.common.exception.BadRequestException;
import com.sic.common.exception.ConflictException;
import com.sic.common.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Centralized REST exception handler converting exceptions into flat ApiError JSON payloads.
 *
 * @brief Global Spring MVC advice producing HolyC-friendly flat error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles missing domain resources.
     *
     * @brief Map ResourceNotFoundException to HTTP 404.
     * @param exception Raised not-found exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 404 ApiError.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            ResourceNotFoundException exception, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    /**
     * Handles domain conflict errors.
     *
     * @brief Map ConflictException to HTTP 409.
     * @param exception Raised conflict exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 409 ApiError.
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(
            ConflictException exception, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    /**
     * Handles explicit domain bad-request errors.
     *
     * @brief Map BadRequestException to HTTP 400.
     * @param exception Raised bad-request exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 400 ApiError.
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequest(
            BadRequestException exception, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    /**
     * Handles Bean Validation failures on request bodies and joins field messages into one flat string.
     *
     * @brief Map MethodArgumentNotValidException to HTTP 400.
     * @param exception Raised validation exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 400 ApiError with combined validation details.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<String> details = new ArrayList<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            details.add(fieldError.getField() + ": " + fieldError.getDefaultMessage());
        }
        for (ObjectError globalError : exception.getBindingResult().getGlobalErrors()) {
            details.add(globalError.getObjectName() + ": " + globalError.getDefaultMessage());
        }
        // Join all validation failures into a single string to avoid nested JSON arrays
        String message = details.isEmpty() ? "Validation failed" : String.join("; ", details);
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Handles Bean Validation constraint violations on query/path parameters or services.
     *
     * @brief Map ConstraintViolationException to HTTP 400.
     * @param exception Raised constraint violation exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 400 ApiError.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException exception, HttpServletRequest request) {
        String message = exception.getConstraintViolations().stream()
                .map(GlobalExceptionHandler::formatViolation)
                .collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Handles malformed JSON or unreadable HTTP request bodies.
     *
     * @brief Map HttpMessageNotReadableException to HTTP 400.
     * @param exception Raised message parsing exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 400 ApiError.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMessageNotReadable(
            HttpMessageNotReadableException exception, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Malformed request payload", request);
    }

    /**
     * Handles database unique/foreign-key constraint violations without leaking SQL details.
     *
     * @brief Map DataIntegrityViolationException to HTTP 409.
     * @param exception Raised persistence integrity exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 409 ApiError.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(
            DataIntegrityViolationException exception, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "Data integrity conflict", request);
    }

    /**
     * Handles authorization failures triggered within MVC or method-level security.
     *
     * @brief Map AccessDeniedException to HTTP 403.
     * @param exception Raised access-denied exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 403 ApiError.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            AccessDeniedException exception, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "Access denied", request);
    }

    /**
     * Handles authentication failures propagated through MVC.
     *
     * @brief Map AuthenticationException to HTTP 401.
     * @param exception Raised authentication exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat 401 ApiError.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(
            AuthenticationException exception, HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "Authentication required", request);
    }

    /**
     * Handles Spring ResponseStatusException instances (for example from auth services).
     *
     * @brief Map ResponseStatusException to a flat ApiError preserving its HTTP status.
     * @param exception Raised response-status exception.
     * @param request Current HTTP request.
     * @return ResponseEntity containing a flat ApiError with the matching status code.
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(
            ResponseStatusException exception, HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return buildResponse(status, exception.getReason(), request);
    }

    private static String formatViolation(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath() == null ? "" : violation.getPropertyPath().toString();
        if (propertyPath.isBlank()) {
            return violation.getMessage();
        }
        return propertyPath + ": " + violation.getMessage();
    }

    private static ResponseEntity<ApiError> buildResponse(
            HttpStatus status, String message, HttpServletRequest request) {
        String path = (request == null) ? "" : request.getRequestURI();
        return ResponseEntity.status(status).body(ApiError.of(status, message, path));
    }
}
