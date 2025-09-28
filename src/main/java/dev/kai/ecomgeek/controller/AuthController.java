package dev.kai.ecomgeek.controller;

import dev.kai.ecomgeek.dto.request.LoginRequest;
import dev.kai.ecomgeek.dto.request.RefreshTokenRequest;
import dev.kai.ecomgeek.dto.request.RegisterRequest;
import dev.kai.ecomgeek.dto.response.ApiResponse;
import dev.kai.ecomgeek.dto.response.AuthResponse;
import dev.kai.ecomgeek.service.impl.AuthServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Validated
@Slf4j
@Tag(name = "Authentication", description = "User authentication management ")
public class AuthController {

    AuthServiceImpl authService;

    @Operation(summary = "User login", description = "Authenticate user with email and password")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @RequestBody @Valid LoginRequest request) {

        log.info("Login attempt for: {}", request.getEmail());

        AuthResponse authResponse = authService.login(request);

        ApiResponse<AuthResponse> apiResponse = ApiResponse.success(authResponse, "Login success");

        return ResponseEntity.ok(apiResponse);
    }

    @Operation(summary = "User registration", description = "Create new user account")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        log.info("Register attempt for: {}", request.getEmail());

        AuthResponse authResponse = authService.register(request);

        ApiResponse<AuthResponse> apiResponse = ApiResponse.success(authResponse, "Register success");

        return ResponseEntity.ok(apiResponse);
    }

    @Operation(summary = "Refresh access token", description = "Generate new access token using refresh token")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
        log.info("Token refresh attempt for: {}", refreshTokenRequest.getRefreshToken());

        AuthResponse authResponse = authService.refreshToken(refreshTokenRequest);

        ApiResponse<AuthResponse> apiResponse = ApiResponse.success(authResponse, "Token refreshed");

        return ResponseEntity.ok(apiResponse);

    }

}
