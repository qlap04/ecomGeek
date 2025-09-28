package dev.kai.ecomgeek.util;


import dev.kai.ecomgeek.config.JwtProperties;
import dev.kai.ecomgeek.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JwtUtil {
    JwtProperties jwtProperties;

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtProperties.getSecretKey().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(User user) {
        Map<String, Object> claims = new HashMap<>();

        claims.put("userId", user.getId());
        claims.put("name", user.getName());
        claims.put("email", user.getEmail());

        // Lấy authorities từ role
        List<String> authorities = new ArrayList<>();
        if (user.getRole() != null && user.getRole().getPrivileges() != null) {
            authorities = user.getRole().getPrivileges().stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());
        }
        claims.put("authorities", authorities);

        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtProperties.getAccessTokenExpiration());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getId().toString())  // Subject = user ID
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    public String generateRefreshToken(User user) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtProperties.getRefreshTokenExpiration());

        return Jwts.builder()
                .setSubject(user.getId().toString())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    public Long getUserIdFromToken(String token) {
        String subject = getClaims(token).getSubject();
        return Long.parseLong(subject);
    }

    public String getEmailFromToken(String token) {
        return (String) getClaims(token).get("email");
    }

    public List<String> getAuthoritiesFromToken(String token) {
        Claims claims = getClaims(token);
        return (List<String>) claims.get("authorities");
    }

    private Claims getClaims(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            log.error("JWT parsing error: {}", e.getMessage());
            throw new RuntimeException("Invalid token");
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            Date expiration = getClaims(token).getExpiration();
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
    public boolean validateToken(String token) {
        return !isTokenExpired(token);
    }
}
