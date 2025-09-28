package dev.kai.ecomgeek.service.dao;

import dev.kai.ecomgeek.dto.request.LoginRequest;
import dev.kai.ecomgeek.dto.request.RefreshTokenRequest;
import dev.kai.ecomgeek.dto.request.RegisterRequest;
import dev.kai.ecomgeek.dto.response.AuthResponse;

public interface AuthDAO {
    AuthResponse login(LoginRequest loginRequest);
    AuthResponse register(RegisterRequest registerRequest);
    AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest);
}
