package com.silvertouch.attendancemanagement.controller;

import com.silvertouch.attendancemanagement.dto.*;
import com.silvertouch.attendancemanagement.model.Users;
import com.silvertouch.attendancemanagement.repository.UserRepository;
import com.silvertouch.attendancemanagement.security.JwtUtills;
import com.silvertouch.attendancemanagement.services.AuthService;
import com.silvertouch.attendancemanagement.services.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtills jwtUtils;
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;

    public AuthController(
            AuthService authService,
            JwtUtills jwtUtils,
            AuthenticationService authenticationService,
            UserRepository userRepository
    ) {
        this.authService = authService;
        this.jwtUtils = jwtUtils;
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
    }

    // ================= SIGNUP =================
    @PostMapping("/signup")
    public ResponseEntity<?> signup(
            @Valid @RequestBody UserSignupDTO dto,
            HttpServletResponse response
    ) {
        Users user = authService.signup(dto);

        String token = jwtUtils.generateToken(user.getId());
        response.setHeader(HttpHeaders.SET_COOKIE, createCookie(token).toString());

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponseDTO<>(
                        "SUCCESS",
                        "Account created successfully",
                        new UserResponseDTO(user)
                )
        );
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody UserLoginDTO dto,
            HttpServletResponse response
    ) {
        Users user = authService.login(dto);

        String token = jwtUtils.generateToken(user.getId());
        response.setHeader(HttpHeaders.SET_COOKIE, createCookie(token).toString());

        UserResponseDTO userData = new UserResponseDTO(user);
        userData.setToken(token);

        return ResponseEntity.ok(
                new ApiResponseDTO<>("SUCCESS", "Login successful", userData)
        );
    }

    // ================= LOGOUT =================
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {

        Users currentUser = authenticationService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponseDTO<>("FAILURE", "Not logged in"));
        }

        currentUser.setLastLogoutTime(Instant.now());
        userRepository.save(currentUser);

        ResponseCookie deleteCookie = ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .secure(false)
                .build();

        response.setHeader(HttpHeaders.SET_COOKIE, deleteCookie.toString());

        return ResponseEntity.ok(
                new ApiResponseDTO<>("SUCCESS", "Logout successful")
        );
    }

    // ================= CHECK USER =================
    @GetMapping("/check-user")
    public ResponseEntity<?> checkUser() {
        try {
            Users user = authenticationService.getCurrentUser();

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponseDTO<>("FAILURE", "User not authenticated"));
            }

            return ResponseEntity.ok(
                    new ApiResponseDTO<>(
                            "SUCCESS",
                            "User authenticated",
                            new UserResponseDTO(user)
                    )
            );

        } catch (AuthenticationCredentialsNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponseDTO<>("FAILURE", "User not authenticated"));
        }
    }

    // ================= COOKIE =================
    private ResponseCookie createCookie(String token) {
        return ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(false) // true in production
                .sameSite("Lax")
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();
    }
}
