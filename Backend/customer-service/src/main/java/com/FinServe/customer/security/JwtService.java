package com.FinServe.customer.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms:86400000}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(UserPrincipal principal) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", principal.getUserId());
        claims.put("role", principal.getRole());
        claims.put("fullName", principal.getFullName());
        if (principal.getCustomerId() != null) {
            claims.put("customerId", principal.getCustomerId());
        }
        if (principal.getEmployeeId() != null) {
            claims.put("employeeId", principal.getEmployeeId());
        }

        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .claims(claims)
                .subject(principal.getEmail())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public UserPrincipal extractPrincipal(String token) {
        Claims claims = parseClaims(token);
        Long userId = claims.get("userId", Long.class);
        Long customerId = claims.get("customerId", Long.class);
        Long employeeId = claims.get("employeeId", Long.class);
        String role = claims.get("role", String.class);
        String fullName = claims.get("fullName", String.class);
        return new UserPrincipal(userId, customerId, employeeId, claims.getSubject(), fullName, role);
    }
}
