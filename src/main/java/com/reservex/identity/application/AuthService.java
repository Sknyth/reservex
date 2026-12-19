package com.reservex.identity.application;

import com.reservex.identity.api.UserDto;
import com.reservex.identity.api.UserMapper;
import com.reservex.identity.domain.EmailAddress;
import com.reservex.identity.domain.UserEntity;
import com.reservex.identity.infrastructure.UserRepository;
import com.reservex.shared.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public record AuthResponse(String accessToken, String refreshToken, UserDto user) {}

    public AuthResponse createUser(String firstName, String lastName, String email, String password) {
        email = normalizeEmail(email);
        firstName = firstName.trim();
        lastName = lastName.trim();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User with this email already exists");
        }

        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPasswordHash(bcrypt.encode(password));
        return startSession(user);
    }

    public AuthResponse signIn(String email, String password) {
        email = normalizeEmail(email);

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidCredentials();
        }

        UserEntity user = userRepository.findByEmail(email).orElseThrow(AuthService::invalidCredentials);

        if (!user.isEnabled() || !bcrypt.matches(password, user.getPasswordHash())) {
            throw invalidCredentials();
        }

        return startSession(user);
    }

    public String refreshAccessToken(String refreshToken) {
        UUID userId = jwtService.verifyRefreshToken(refreshToken);
        if (userId == null) {
            throw invalidRefreshToken();
        }
        UserEntity user = userRepository.findById(userId).orElseThrow(AuthService::invalidRefreshToken);
        if (!user.isEnabled() || !hashRefreshToken(refreshToken).equals(user.getRefreshToken())) {
            throw invalidRefreshToken();
        }
        return accessTokenFor(user);
    }

    private AuthResponse startSession(UserEntity user) {
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        user.setRefreshToken(hashRefreshToken(refreshToken));
        UserEntity saved = userRepository.save(user);
        return new AuthResponse(accessTokenFor(saved), refreshToken, userMapper.toDto(saved));
    }

    private String accessTokenFor(UserEntity user) {
        return jwtService.generateToken(user.getId(), user.getRole().name(), user.getFirstName(), user.getLastName());
    }

    private static String normalizeEmail(String email) {
        try {
            return EmailAddress.normalize(email);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email");
        }
    }

    private static String hashRefreshToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private static ResponseStatusException invalidRefreshToken() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
    }

    private static ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
}
