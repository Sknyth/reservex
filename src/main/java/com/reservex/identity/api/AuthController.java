package com.reservex.identity.api;

import com.reservex.identity.application.AuthService;
import com.reservex.shared.security.JwtCookieFilter;
import com.reservex.shared.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_COOKIE = "refreshToken";
    private static final String REFRESH_PATH = "/refresh";

    private final AuthService authService;

    @Value("${app.cookie-secure:true}")
    private boolean secureCookie;

    @PostMapping("/signUp")
    public ResponseEntity<UserDto> signUp(
            @Valid @RequestBody SignUpRequest request,
            HttpServletResponse response
    ) {
        var authResult = authService.createUser(request.firstName(), request.lastName(), request.email(), request.password());
        setTokenCookies(response, authResult);
        return ResponseEntity.status(HttpStatus.CREATED).body(authResult.user());
    }

    @PostMapping("/signIn")
    public ResponseEntity<UserDto> signIn(
            @Valid @RequestBody SignInRequest request,
            HttpServletResponse response
    ) {
        var authResult = authService.signIn(request.email(), request.password());
        setTokenCookies(response, authResult);
        return ResponseEntity.ok(authResult.user());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @PostMapping(REFRESH_PATH)
    public ResponseEntity<Void> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse response
    ) {
        setAccessCookie(response, authService.refreshAccessToken(refreshToken));
        return ResponseEntity.noContent().build();
    }

    private void setTokenCookies(HttpServletResponse response, AuthService.AuthResponse authResult) {
        setAccessCookie(response, authResult.accessToken());
        response.addHeader(HttpHeaders.SET_COOKIE, tokenCookie(REFRESH_COOKIE,
                authResult.refreshToken(), "/api/auth" + REFRESH_PATH, JwtService.REFRESH_TOKEN_LIFETIME).toString());
    }

    private void setAccessCookie(HttpServletResponse response, String accessToken) {
        response.addHeader(HttpHeaders.SET_COOKIE, tokenCookie(JwtCookieFilter.COOKIE_NAME,
                accessToken, "/", JwtService.ACCESS_TOKEN_LIFETIME).toString());
    }

    private ResponseCookie tokenCookie(String name, String token, String path, Duration lifetime) {
        return ResponseCookie.from(name, token)
                .httpOnly(true)
                .secure(secureCookie)
                .path(path)
                .maxAge(lifetime)
                .sameSite("Strict")
                .build();
    }
}
