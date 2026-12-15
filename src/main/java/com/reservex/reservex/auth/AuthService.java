package com.reservex.reservex.auth;

import com.reservex.reservex.model.UserEntity;
import com.reservex.reservex.security.JwtService;
import com.reservex.reservex.user.EmailAddress;
import com.reservex.reservex.user.UserDto;
import com.reservex.reservex.user.UserRepository;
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

    public record AuthResponse(String accessToken, String refreshToken, UserDto user) {}

    public AuthResponse createUser(String firstName, String lastName, String email, String password) {
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank() || email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be empty");
        }

        email = EmailAddress.normalize(email);
        firstName = firstName.trim();
        lastName = lastName.trim();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("User with this email already exists");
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
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
        }

        try {
            email = EmailAddress.normalize(email);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email");
        }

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
        return new AuthResponse(accessTokenFor(saved), refreshToken, UserDto.fromEntity(saved));
    }

    private String accessTokenFor(UserEntity user) {
        return jwtService.generateToken(user.getId(), user.getRole().name(), user.getFirstName(), user.getLastName());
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
