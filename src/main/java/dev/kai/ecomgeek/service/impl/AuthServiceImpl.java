package dev.kai.ecomgeek.service.impl;

import dev.kai.ecomgeek.dto.request.LoginRequest;
import dev.kai.ecomgeek.dto.request.RefreshTokenRequest;
import dev.kai.ecomgeek.dto.request.RegisterRequest;
import dev.kai.ecomgeek.dto.response.AuthResponse;
import dev.kai.ecomgeek.exception.BusinessException;
import dev.kai.ecomgeek.exception.ErrorCode;
import dev.kai.ecomgeek.mapper.UserMapper;
import dev.kai.ecomgeek.model.User;
import dev.kai.ecomgeek.repository.RoleRepository;
import dev.kai.ecomgeek.repository.UserRepository;
import dev.kai.ecomgeek.service.dao.AuthDAO;
import dev.kai.ecomgeek.util.JwtUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthDAO {
    UserRepository userRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;
    AuthenticationManager authenticationManager;
    JwtUtil jwtUtils;
    UserMapper userMapper;

    public AuthResponse login(LoginRequest loginRequest) {
        log.info("Login attempt for: {}", loginRequest.getEmail());

        // Authenticate Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        User user = userRepository.findByEmailAndIsDeletedFalse(loginRequest.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // create tokens
        String accessToken = jwtUtils.generateAccessToken(user);
        String refreshToken = jwtUtils.generateRefreshToken(user);

        log.info("Login successful for: {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(86400L)
                .userInfo(userMapper.toUserInfo(user))
                .build();

    }

    public AuthResponse register(RegisterRequest registerRequest) {
        log.info("Register attempt for: {}", registerRequest.getEmail());

        // Validate user uniqueness
        validateUserUniqueness(registerRequest);

        // Map request to entity
        User user = userMapper.registerRequestToEntity(registerRequest);

        User savedUser = userRepository.save(user);
        log.info("User registered: {}", savedUser.getEmail());

        // Auto login after registration
        return login(userMapper.toLoginRequest(registerRequest));
    }

    public AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        // Validate refresh token
        if (!jwtUtils.validateToken(refreshTokenRequest.getRefreshToken())) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        // Get user from refresh token
        Long userId = jwtUtils.getUserIdFromToken(refreshTokenRequest.getRefreshToken());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // Generate new access token
        String newAccessToken = jwtUtils.generateAccessToken(user);

        log.info("Token refreshed for user: {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshTokenRequest.getRefreshToken()) // Keep same refresh token
                .tokenType("Bearer")
                .expiresIn(86400L)
                .userInfo(userMapper.toUserInfo(user))
                .build();
    }

    private void validateUserUniqueness(RegisterRequest request) {
        BusinessException.Builder validation = BusinessException.builder(ErrorCode.VALIDATION_FAILED)
                .message("User validation failed");

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            validation.addError("email", ErrorCode.USER_ALREADY_EXISTS_BY_EMAIL, request.getEmail());
        }

        if (request.getName() != null && userRepository.existsByName(request.getName())) {
            log.warn("Phone already exists: {}", request.getName());
            validation.addError("phone", ErrorCode.USER_ALREADY_EXISTS_BY_USERNAME, request.getName());
        }

        validation.throwIfHasErrors();
    }
}
