package dev.kai.ecomgeek.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;


@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ==== SUCCESS & GENERAL (1xxx) ====
    SUCCESS(1000, "Operation completed successfully", HttpStatus.OK),

    // ==== AUTHENTICATION & AUTHORIZATION (2xxx) ====
    UNAUTHENTICATED(2001, "Authentication required", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(2002, "Access denied - insufficient permissions", HttpStatus.FORBIDDEN),
    TOKEN_EXPIRED(2003, "Access token has expired", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(2004, "Invalid or malformed token", HttpStatus.UNAUTHORIZED),
    TOKEN_MISSING(2005, "Access token is required", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS(2006, "Invalid email or password", HttpStatus.UNAUTHORIZED),
    ACCOUNT_LOCKED(2007, "Account has been locked due to multiple failed attempts", HttpStatus.UNAUTHORIZED),
    ACCOUNT_DISABLED(2008, "Account has been disabled", HttpStatus.FORBIDDEN),
    SESSION_EXPIRED(2009, "Session has expired", HttpStatus.UNAUTHORIZED),

    // ==== VALIDATION & INPUT ERRORS (3xxx) ====
    VALIDATION_FAILED(3001, "Input validation failed", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST_FORMAT(3002, "Request format is invalid", HttpStatus.BAD_REQUEST),
    MISSING_REQUIRED_FIELD(3003, "Required field '{0}' is missing", HttpStatus.BAD_REQUEST),
    INVALID_FIELD_VALUE(3004, "Invalid value for field '{0}': {1}", HttpStatus.BAD_REQUEST),
    INVALID_VALUE(3004, "Invalid value fields '{0}'", HttpStatus.BAD_REQUEST),
    FIELD_TOO_LONG(3005, "Field '{0}' exceeds maximum length of {1} characters", HttpStatus.BAD_REQUEST),
    FIELD_TOO_SHORT(3006, "Field '{0}' must be at least {1} characters long", HttpStatus.BAD_REQUEST),

    // Specific validation errors
    INVALID_NAME(3011, "Name is invalid", HttpStatus.BAD_REQUEST),
    INVALID_COUNTRY(3011, "Country is invalid", HttpStatus.BAD_REQUEST),
    INVALID_IDCARD(3011, "ID Card is invalid", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL_FORMAT(3011, "Email address format is invalid", HttpStatus.BAD_REQUEST),
    INVALID_PHONE_FORMAT(3012, "Phone number format is invalid", HttpStatus.BAD_REQUEST),
    INVALID_DATE_FORMAT(3013, "Date format is invalid. Expected format: yyyy-MM-dd", HttpStatus.BAD_REQUEST),
    INVALID_ENUM_VALUE(3014, "Invalid value '{0}' for field '{1}'. Allowed values: {2}", HttpStatus.BAD_REQUEST),

    // Password validation
    PASSWORD_TOO_WEAK(3021, "Password does not meet security requirements", HttpStatus.BAD_REQUEST),
    PASSWORD_TOO_SHORT(3022, "Password must be at least {0} characters long", HttpStatus.BAD_REQUEST),
    PASSWORD_MISSING_UPPERCASE(3023, "Password must contain at least one uppercase letter", HttpStatus.BAD_REQUEST),
    PASSWORD_MISSING_LOWERCASE(3024, "Password must contain at least one lowercase letter", HttpStatus.BAD_REQUEST),
    PASSWORD_MISSING_DIGIT(3025, "Password must contain at least one digit", HttpStatus.BAD_REQUEST),
    PASSWORD_MISSING_SPECIAL_CHAR(3026, "Password must contain at least one special character", HttpStatus.BAD_REQUEST),

    // ==== BUSINESS LOGIC ERRORS (4xxx) ====

    // User management
    USER_NOT_FOUND(4001, "User with identifier '{0}' not found", HttpStatus.NOT_FOUND),
    ADDRESS_NOT_FOUND(4001, "address with identifier '{0}' not found", HttpStatus.NOT_FOUND),
    ADDRESS_INVALID(4001, "Invalid shipping address", HttpStatus.BAD_REQUEST),
    USER_ALREADY_EXISTS(4002, "User already exists", HttpStatus.CONFLICT),
    USER_ALREADY_EXISTS_BY_EMAIL(4002, "User with email '{0}' already exists", HttpStatus.CONFLICT),
    USER_ALREADY_EXISTS_BY_USERNAME(4002, "User with name '{0}' already exists", HttpStatus.CONFLICT),
    USER_ALREADY_EXISTS_BY_ID_CARD(4002, "User with idCard '{0}' already exists", HttpStatus.CONFLICT),


    USER_EMAIL_NOT_VERIFIED(4003, "Email address must be verified before proceeding", HttpStatus.BAD_REQUEST),
    USER_PROFILE_INCOMPLETE(4004, "User profile is incomplete. Please update: {0}", HttpStatus.BAD_REQUEST),

    //PRODUCT management
    PRODUCT_NOT_FOUND(4011, "Product with identifier '{0}' not found", HttpStatus.NOT_FOUND),
    PRODUCT_NAME_TOO_LONG(4006, "Product name must be <= 50 characters", HttpStatus.BAD_REQUEST),

    // ROLE management
    ROLE_NOT_FOUND(4011, "Role with '{0}' name not found", HttpStatus.NOT_FOUND),
    PRODUCT_OUT_OF_STOCK(4012, "Product '{0}' is currently out of stock", HttpStatus.BAD_REQUEST),
    PRODUCT_INSUFFICIENT_STOCK(4013, "Insufficient stock for product '{0}'. Available: {1}, Requested: {2}", HttpStatus.BAD_REQUEST),
    PRODUCT_DISCONTINUED(4014, "Product '{0}' has been discontinued", HttpStatus.BAD_REQUEST),

    // Token management
    INVALID_REFRESH_TOKEN(4021, "Invalid refresh token", HttpStatus.NOT_FOUND),

    // Payment & Financial
    INSUFFICIENT_BALANCE(4031, "Insufficient account balance. Required: {0}, Available: {1}", HttpStatus.BAD_REQUEST),
    PAYMENT_METHOD_NOT_FOUND(4032, "Payment method '{0}' not found", HttpStatus.NOT_FOUND),
    PAYMENT_DECLINED(4033, "Payment was declined by the payment processor", HttpStatus.BAD_REQUEST),
    REFUND_NOT_ALLOWED(4034, "Refund is not allowed for this transaction", HttpStatus.BAD_REQUEST),
    TRANSACTION_LIMIT_EXCEEDED(4035, "Transaction amount {0} exceeds daily limit of {1}", HttpStatus.BAD_REQUEST),

    // Cart & Wishlist
    CATEGORY_EMPTY(4041, "Category list is empty", HttpStatus.BAD_REQUEST),
    CART_EMPTY(4041, "Shopping cart is empty", HttpStatus.BAD_REQUEST),
    CART_ITEM_NOT_FOUND(4042, "Item not found in shopping cart", HttpStatus.NOT_FOUND),
    WISHLIST_ITEM_EXISTS(4043, "Item already exists in wishlist", HttpStatus.CONFLICT),

    // ==== RESOURCE MANAGEMENT (5xxx) ====
    RESOURCE_NOT_FOUND(5001, "Requested resource not found", HttpStatus.NOT_FOUND),
    RESOURCE_ALREADY_EXISTS(5002, "Resource already exists", HttpStatus.CONFLICT),
    RESOURCE_ACCESS_DENIED(5003, "Access to resource '{0}' is denied", HttpStatus.FORBIDDEN),
    RESOURCE_LOCKED(5004, "Resource '{0}' is currently locked by another process", HttpStatus.CONFLICT),
    RESOURCE_EXPIRED(5005, "Resource '{0}' has expired", HttpStatus.GONE),

    // File management
    FILE_NOT_FOUND(5011, "File '{0}' not found", HttpStatus.NOT_FOUND),
    FILE_TOO_LARGE(5012, "File size {0} MB exceeds maximum allowed size of {1} MB", HttpStatus.BAD_REQUEST),
    INVALID_FILE_FORMAT(5013, "Invalid file format. Allowed formats: {0}", HttpStatus.BAD_REQUEST),
    FILE_UPLOAD_FAILED(5014, "Failed to upload file '{0}'", HttpStatus.INTERNAL_SERVER_ERROR),

    // ==== EXTERNAL SERVICES (6xxx) ====
    EXTERNAL_SERVICE_UNAVAILABLE(6001, "External service '{0}' is currently unavailable", HttpStatus.SERVICE_UNAVAILABLE),
    EXTERNAL_SERVICE_TIMEOUT(6002, "Request to external service '{0}' timed out", HttpStatus.REQUEST_TIMEOUT),
    EXTERNAL_SERVICE_ERROR(6003, "External service '{0}' returned an error: {1}", HttpStatus.BAD_GATEWAY),

    // Third-party integrations
    PAYMENT_GATEWAY_ERROR(6011, "Payment gateway error: {0}", HttpStatus.BAD_GATEWAY),
    SHIPPING_SERVICE_ERROR(6012, "Shipping service error: {0}", HttpStatus.BAD_GATEWAY),
    EMAIL_SERVICE_ERROR(6013, "Email service error: {0}", HttpStatus.BAD_GATEWAY),
    SMS_SERVICE_ERROR(6014, "SMS service error: {0}", HttpStatus.BAD_GATEWAY),

    // ==== SYSTEM & INFRASTRUCTURE (9xxx) ====
    INTERNAL_SERVER_ERROR(9001, "An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR),
    DATABASE_CONNECTION_ERROR(9002, "Database connection error", HttpStatus.INTERNAL_SERVER_ERROR),
    DATABASE_QUERY_ERROR(9003, "Database query execution failed", HttpStatus.INTERNAL_SERVER_ERROR),
    CACHE_ERROR(9004, "Cache service error", HttpStatus.INTERNAL_SERVER_ERROR),
    CONFIGURATION_ERROR(9005, "System configuration error", HttpStatus.INTERNAL_SERVER_ERROR),

    // Rate limiting & Capacity
    RATE_LIMIT_EXCEEDED(9011, "Rate limit exceeded. Maximum {0} requests per {1}", HttpStatus.TOO_MANY_REQUESTS),
    QUOTA_EXCEEDED(9012, "Quota exceeded for '{0}'. Limit: {1}", HttpStatus.TOO_MANY_REQUESTS),
    SERVICE_UNAVAILABLE(9013, "Service is temporarily unavailable", HttpStatus.SERVICE_UNAVAILABLE),
    MAINTENANCE_MODE(9014, "System is under maintenance. Please try again later", HttpStatus.SERVICE_UNAVAILABLE);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
