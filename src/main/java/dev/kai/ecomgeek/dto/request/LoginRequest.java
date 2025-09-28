package dev.kai.ecomgeek.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @Email(message = "INVALID_EMAIL_FORMAT")
    @NotBlank(message = "Email is required")
    @Schema(description = "User email address", example = "admin@gmail.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "PASSWORD_TOO_SHORT")
    @Schema(description = "User password", example = "admin123")
    private String password;
}