package dev.kai.ecomgeek.exception;


import dev.kai.ecomgeek.dto.response.ApiResponse;
import dev.kai.ecomgeek.dto.response.ApiResponse.FieldError;
import dev.kai.ecomgeek.util.MessageFormatUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.stream.Collectors;


@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ==== BUSINESS EXCEPTIONS ====
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        log.warn("Business exception: {}", ex.getMessage());

        ApiResponse.ApiResponseBuilder<Void> responseBuilder = ApiResponse.<Void>builder()
                .success(false)
                .code(ex.getErrorCode().getCode())
                .message(ex.getMessage())
                .path(getCurrentPath());

        // Add field errors if present
        if (ex.hasFieldErrors()) {
            responseBuilder.errors(ex.getFieldErrors());
            log.warn("Business exception has {} field errors", ex.getFieldErrorCount());
        }

        ApiResponse<Void> response = responseBuilder.build();

        return ResponseEntity
                .status(ex.getErrorCode().getHttpStatus())
                .body(response);
    }

    // ==== VALIDATION EXCEPTIONS ====
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        log.warn("Validation failed: {}", ex.getMessage());

        List<FieldError> fieldErrors = extractFieldErrors(ex.getBindingResult());

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .code(ErrorCode.VALIDATION_FAILED.getCode())
                .message("Validation failed")
                .errors(fieldErrors)
                .path(getCurrentPath())
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Invalid argument provided: {}", ex.getMessage());

        // Extract field name from exception message if possible
        String fieldName = extractFieldNameFromException(ex);

        ApiResponse.ApiResponseBuilder<Void> responseBuilder = ApiResponse.<Void>builder()
                .success(false)
                .code(ErrorCode.VALIDATION_FAILED.getCode())
                .message("Invalid parameter value")
                .path(getCurrentPath());

        // Add field error if we can determine the field
        if (fieldName != null) {
            FieldError fieldError = FieldError.builder()
                    .field(fieldName)
                    .rejectedValue(null) // Could extract this too if needed
                    .message(ex.getMessage())
                    .build();
            responseBuilder.errors(List.of(fieldError));
        }

        return ResponseEntity.badRequest().body(responseBuilder.build());
    }


    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolationException(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());

        List<FieldError> fieldErrors = ex.getConstraintViolations().stream()
                .map(this::toFieldError)
                .collect(Collectors.toList());

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .code(ErrorCode.VALIDATION_FAILED.getCode())
                .message("Parameter validation failed")
                .errors(fieldErrors)
                .path(getCurrentPath())
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    // ==== SECURITY EXCEPTIONS ====
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .code(ErrorCode.UNAUTHENTICATED.getCode())
                .message("Authentication required")
                .path(getCurrentPath())
                .build();

        return ResponseEntity
                .status(ErrorCode.UNAUTHENTICATED.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        log.warn("Login failed: Bad credentials");

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .code(ErrorCode.INVALID_CREDENTIALS.getCode())
                .message(ErrorCode.INVALID_CREDENTIALS.getMessage())
                .path(getCurrentPath())
                .build();


        return ResponseEntity
                .status(ErrorCode.INVALID_CREDENTIALS.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .code(ErrorCode.UNAUTHORIZED.getCode())
                .message("Access denied")
                .path(getCurrentPath())
                .build();

        return ResponseEntity
                .status(ErrorCode.UNAUTHORIZED.getHttpStatus())
                .body(response);
    }

//    @ExceptionHandler(ValidationException.class)
//    public ResponseEntity<ApiResponse<Void>> handleValidationException(ValidationException ex) {
//        log.warn("Custom validation failed: {}", ex.getMessage());
//
//        ApiResponse<Void> response = ApiResponse.<Void>builder()
//                .success(false)
//                .code(ErrorCode.VALIDATION_FAILED.getCode())
//                .message(ex.getMessage())
//                .errors(ex.getFieldErrors())
//                .path(getCurrentPath())
//                .build();
//
//        return ResponseEntity.badRequest().body(response);
//    }

    // ==== DATABASE EXCEPTIONS ====
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.error("Database constraint violation: {}", ex.getMessage());

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .code(ErrorCode.USER_ALREADY_EXISTS_BY_EMAIL.getCode())
                .message("Data constraint violation")
                .path(getCurrentPath())
                .build();

        return ResponseEntity
                .status(ErrorCode.USER_ALREADY_EXISTS_BY_EMAIL.getHttpStatus())
                .body(response);
    }

    // ==== CATCH ALL ====
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error("Unexpected error: ", ex);

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .code(ErrorCode.INTERNAL_SERVER_ERROR.getCode())
                .message("Internal server error")
                .path(getCurrentPath())
                .build();

        return ResponseEntity
                .status(ErrorCode.INTERNAL_SERVER_ERROR.getHttpStatus())
                .body(response);
    }

    // ==== ENHANCED HELPER METHODS ====

    private List<FieldError> extractFieldErrors(BindingResult bindingResult) {
        return bindingResult.getFieldErrors().stream()
                .map(error -> {
                    String message = resolveErrorMessage(error.getDefaultMessage(), error);
                    return FieldError.builder()
                            .field(error.getField())
                            .rejectedValue(error.getRejectedValue())
                            .message(message)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private String resolveErrorMessage(String defaultMessage, org.springframework.validation.FieldError fieldError) {
        try {
            // Try to resolve as ErrorCode enum
            ErrorCode errorCode = ErrorCode.valueOf(defaultMessage);

            // Get the base message from ErrorCode
            String message = errorCode.getMessage();

            // Handle parameter substitution for validation messages
            if (message.contains("{0}")) {
                Object[] args = extractValidationParameters(fieldError);
                return MessageFormatUtil.formatMessage(message, args);
            }

            return message;
        } catch (IllegalArgumentException e) {
            // Not an ErrorCode enum, return original message
            return defaultMessage;
        }
    }

    private Object[] extractValidationParameters(org.springframework.validation.FieldError fieldError) {
        Object[] arguments = fieldError.getArguments();
        String code = fieldError.getCode();

        if ("Size".equals(code) && arguments != null && arguments.length > 2) {
            // For @Size: arguments = [field_name, max, min]
            Integer min = (Integer) arguments[2];
            Integer max = (Integer) arguments[1];
            return new Object[]{min, max};
        }

        if ("Min".equals(code) && arguments != null && arguments.length > 1) {
            return new Object[]{arguments[1]};
        }

        if ("Max".equals(code) && arguments != null && arguments.length > 1) {
            return new Object[]{arguments[1]};
        }

        if (arguments != null && arguments.length > 1) {
            Object[] params = new Object[arguments.length - 1];
            System.arraycopy(arguments, 1, params, 0, params.length);
            return params;
        }

        return new Object[0];
    }

    private FieldError toFieldError(ConstraintViolation<?> violation) {
        return FieldError.builder()
                .field(violation.getPropertyPath().toString())
                .rejectedValue(violation.getInvalidValue())
                .message(violation.getMessage())
                .build();
    }

    private String extractFieldNameFromException(IllegalArgumentException ex) {
        String message = ex.getMessage();
        if (message == null) return null;

        // For enum errors: "No enum constant dev.kai.ecom.enums.Gender.INVALID_VALUE"
        if (message.contains("No enum constant")) {
            // Could parse and return something like "gender"
            return "enumValue";
        }

        // Add more patterns as needed
        return null;
    }

    private String getCurrentPath() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attrs.getRequest();
            return request.getRequestURI();
        } catch (Exception e) {
            return null;
        }
    }
}
