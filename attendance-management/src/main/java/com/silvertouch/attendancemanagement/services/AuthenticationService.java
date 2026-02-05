package com.silvertouch.attendancemanagement.services;

import com.silvertouch.attendancemanagement.exception.ResourceNotFoundException;
import com.silvertouch.attendancemanagement.model.Users;
import com.silvertouch.attendancemanagement.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthenticationService {

    private static UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        AuthenticationService.userRepository = userRepository;
    }

    public static Users getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("User not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof UUID)) {
            throw new AuthenticationCredentialsNotFoundException("Invalid authentication principal");
        }

        UUID userId = (UUID) principal;

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
