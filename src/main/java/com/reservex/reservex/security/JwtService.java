package com.reservex.reservex.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    public static final Duration ACCESS_TOKEN_LIFETIME = Duration.ofMinutes(15);
    public static final Duration REFRESH_TOKEN_LIFETIME = Duration.ofDays(7);

    private static final String TOKEN_TYPE = "tokenType";
    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";

    private final SecretKey key;
    private final JwtParser parser;

    public JwtService(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.parser = Jwts.parser().verifyWith(key).build();
    }

    public String generateToken(UUID userId, String role, String firstName, String lastName) {
        return tokenBuilder(userId, ACCESS, ACCESS_TOKEN_LIFETIME)
                .claim("role", role)
                .claim("firstName", firstName)
                .claim("lastName", lastName)
                .compact();
    }

    public String generateRefreshToken(UUID userId) {
        return tokenBuilder(userId, REFRESH, REFRESH_TOKEN_LIFETIME)
                .id(UUID.randomUUID().toString())
                .compact();
    }

    private JwtBuilder tokenBuilder(UUID userId, String type, Duration lifetime) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .claim(TOKEN_TYPE, type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(key);
    }

    public UUID verifyAndGetUserId(String token) {
        return verifyToken(token, ACCESS);
    }

    public UUID verifyRefreshToken(String token) {
        return verifyToken(token, REFRESH);
    }

    private UUID verifyToken(String token, String type) {
        try {
            var claims = parser.parseSignedClaims(token).getPayload();
            String subject = claims.getSubject();
            return type.equals(claims.get(TOKEN_TYPE)) && claims.getExpiration() != null && subject != null
                    ? UUID.fromString(subject) : null;
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
