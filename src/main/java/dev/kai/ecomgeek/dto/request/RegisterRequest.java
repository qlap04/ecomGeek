package dev.kai.ecomgeek.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    @Schema(description = "Full name", example = "Nguyen Van Test")
    private String name;

    @Email(message = "INVALID_EMAIL_FORMAT")
    @NotBlank(message = "Email is required")
    @Schema(description = "Email address", example = "newuser@test.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "PASSWORD_TOO_SHORT")
    @Schema(description = "Password (minimum 6 characters)", example = "123456")
    private String password;

//    @NotBlank(message = "Phone is required")
//    @Schema(description = "Phone number", example = "0987654321")
//    private String phone;
//
//    @NotBlank(message = "Identity is required")
//    @Schema(description = "Identity card number", example = "123456789012")
//    private String identityCard;
}
