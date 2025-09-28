package dev.kai.ecomgeek.exception;

import dev.kai.ecomgeek.dto.response.ApiResponse.FieldError;
import dev.kai.ecomgeek.util.MessageFormatUtil;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;
    private final Object[] args;
    private final List<FieldError> fieldErrors; // ← Support multiple field errors

    // Constructor for single error (existing)
    public BusinessException(ErrorCode errorCode, Object... args) {
        super(MessageFormatUtil.formatMessage(errorCode.getMessage(), args));
        this.errorCode = errorCode;
        this.args = args != null ? args : new Object[0];
        this.fieldErrors = new ArrayList<>();
    }

    // Constructor for multiple field errors
    public BusinessException(ErrorCode errorCode, String message, List<FieldError> fieldErrors) {
        super(message);
        this.errorCode = errorCode;
        this.args = new Object[0];
        this.fieldErrors = fieldErrors != null ? fieldErrors : new ArrayList<>();
    }

    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.args = new Object[0];
        this.fieldErrors = new ArrayList<>();
    }

    public BusinessException(ErrorCode errorCode, Throwable cause, Object... args) {
        super(MessageFormatUtil.formatMessage(errorCode.getMessage(), args), cause);
        this.errorCode = errorCode;
        this.args = args != null ? args : new Object[0];
        this.fieldErrors = new ArrayList<>();
    }

    public Object[] getArgs() {
        return args.clone();
    }

    public boolean hasFieldErrors() {
        return !fieldErrors.isEmpty();
    }

    public int getFieldErrorCount() {
        return fieldErrors.size();
    }

    // ==== STATIC FACTORY METHODS FOR MULTI-FIELD ERRORS ====

    public static BusinessException multiField(ErrorCode errorCode, String message) {
        return new BusinessException(errorCode, message, new ArrayList<>());
    }

    public static Builder builder(ErrorCode errorCode) {
        return new Builder(errorCode);
    }

    // ==== BUILDER PATTERN FOR COLLECTING ERRORS ====

    public static class Builder {
        private final ErrorCode errorCode;
        private final List<FieldError> fieldErrors = new ArrayList<>();
        private String customMessage;

        private Builder(ErrorCode errorCode) {
            this.errorCode = errorCode;
        }

        public Builder message(String message) {
            this.customMessage = message;
            return this;
        }

        public Builder addError(String field, String message, Object rejectedValue) {
            this.fieldErrors.add(FieldError.builder()
                    .field(field)
                    .message(message)
                    .rejectedValue(rejectedValue)
                    .build());
            return this;
        }

        public Builder addError(String field, ErrorCode errorCode, Object... args) {
            String message = MessageFormatUtil.formatMessage(errorCode.getMessage(), args);
            return addError(field, message, args.length > 0 ? args[0] : null);
        }

        public boolean hasErrors() {
            return !fieldErrors.isEmpty();
        }

        public BusinessException build() {
            if (fieldErrors.isEmpty()) {
                return new BusinessException(errorCode);
            }

            String message = customMessage != null ? customMessage :
                    String.format("Validation failed with %d error(s)", fieldErrors.size());

            return new BusinessException(errorCode, message, fieldErrors);
        }

        public BusinessException buildAndThrow() {
            BusinessException ex = build();
            throw ex;
        }

        public void throwIfHasErrors() {
            if (hasErrors()) {
                throw build();
            }
        }
    }
}