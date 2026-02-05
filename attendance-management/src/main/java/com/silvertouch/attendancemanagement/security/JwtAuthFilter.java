package com.silvertouch.attendancemanagement.security;

import com.silvertouch.attendancemanagement.exception.ResourceNotFoundException;
import com.silvertouch.attendancemanagement.model.Users;
import com.silvertouch.attendancemanagement.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;
@Component
@EnableMethodSecurity
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtills jwtUtills;
    private final UserRepository userRepository;

    @Autowired
    public JwtAuthFilter(JwtUtills jwtUtills, UserRepository userRepository) {
        this.jwtUtills = jwtUtills;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String token = extractToken(request);

        if (token != null) {
            try {
                UUID userId = jwtUtills.validateToken(token);

                Users user = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                // Token revocation check
                Instant issuedAt = jwtUtills.getIssuedAt(token);
                if (user.getLastLogoutTime() != null &&
                        issuedAt.isBefore(user.getLastLogoutTime())) {
                    SecurityContextHolder.clearContext();
                    response.sendError(HttpStatus.UNAUTHORIZED.value(), "Token revoked");
                    return;
                }

                // Build authority safely
                String roleName = user.getRole().getName().name(); // ERoles enum
                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority("ROLE_" + roleName);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                user.getId(), // principal = UUID, not entity
                                null,
                                Collections.singletonList(authority)
                        );

                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (Exception ex) {
                logger.warn("JWT authentication failed: {}");
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }
}
