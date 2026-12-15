package com.reservex.reservex.security;

import com.reservex.reservex.model.UserEntity;
import jakarta.persistence.EntityManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class JwtCookieFilter extends OncePerRequestFilter {

    public static final String COOKIE_NAME = "token";

    private final JwtService jwtService;
    private final EntityManager entityManager;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null && req.getCookies() != null) {
            for (Cookie cookie : req.getCookies()) {
                if (!COOKIE_NAME.equals(cookie.getName())) {
                    continue;
                }

                UUID userId = jwtService.verifyAndGetUserId(cookie.getValue());
                UserEntity user = userId == null ? null : entityManager.find(UserEntity.class, userId);
                if (user != null && user.isEnabled()) {
                    var authentication = UsernamePasswordAuthenticationToken.authenticated(
                            userId, null, List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
                    var context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(authentication);
                    SecurityContextHolder.setContext(context);
                }
                break;
            }
        }
        chain.doFilter(req, res);
    }
}
