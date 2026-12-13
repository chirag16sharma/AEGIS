package com.aegis.infrastructure.exception;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.validation.BindException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> notFound(ResourceNotFoundException exception, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "Resource Not Found", exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<ApiErrorResponse> emailAlreadyRegistered(EmailAlreadyRegisteredException exception,
            HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "Conflict", exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<ApiErrorResponse> invalidStatusTransition(InvalidStatusTransitionException exception,
            HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "Invalid Status Transition", exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HandlerMethodValidationException.class, BindException.class})
    public ResponseEntity<ApiErrorResponse> validation(Exception exception, HttpServletRequest request) {
        org.springframework.validation.BindingResult bindingResult = exception instanceof MethodArgumentNotValidException e
                ? e.getBindingResult()
                : exception instanceof BindException e ? e.getBindingResult() : null;
        Map<String, String> details = bindingResult != null
                ? bindingResult.getFieldErrors().stream()
                        .collect(Collectors.toMap(error -> error.getField(), error -> error.getDefaultMessage(),
                                (first, ignored) -> first))
                : Map.of();
        return response(HttpStatus.BAD_REQUEST, "Validation Failed", "Request validation failed", request, details);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> uploadTooLarge(MaxUploadSizeExceededException exception,
            HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "Validation Failed", "Photo must not exceed 5 MiB", request,
                Map.of("photo", "Maximum file size is 5 MiB"));
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ApiErrorResponse> malformedMultipart(MultipartException exception,
            HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "Invalid Multipart Request",
                "Multipart form data could not be parsed", request, Map.of());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiErrorResponse> unreadableRequest(Exception exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "Invalid Request", "Request values could not be parsed", request,
                Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> forbidden(AccessDeniedException exception, HttpServletRequest request) {
        return response(HttpStatus.FORBIDDEN, "Forbidden", "You are not authorized to perform this action", request,
                Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> unauthorized(AuthenticationException exception, HttpServletRequest request) {
        return response(HttpStatus.UNAUTHORIZED, "Unauthorized", "Authentication failed", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> internalError(Exception exception, HttpServletRequest request) {
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "An unexpected error occurred", request, Map.of());
    }

    private ResponseEntity<ApiErrorResponse> response(HttpStatus status, String error, String message,
            HttpServletRequest request, Map<String, String> details) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(Instant.now(), status.value(), error,
                message, request.getRequestURI(), details));
    }
}
