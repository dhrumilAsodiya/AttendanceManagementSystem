package com.silvertouch.attendancemanagement.services;

import com.silvertouch.attendancemanagement.dto.UserLoginDTO;
import com.silvertouch.attendancemanagement.dto.UserSignupDTO;
import com.silvertouch.attendancemanagement.enums.ERoles;
import com.silvertouch.attendancemanagement.model.Roles;
import com.silvertouch.attendancemanagement.model.Users;
import com.silvertouch.attendancemanagement.repository.RoleRepository;
import com.silvertouch.attendancemanagement.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(
            RoleRepository roleRepository,
            UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ================= SIGNUP =================
    public Users signup(UserSignupDTO dto) {

        Roles role = roleRepository.findByName(ERoles.USER)
                .orElseThrow(() -> new IllegalStateException(
                        "Default role USER not found. Insert roles into DB first."
                ));

        Users user = new Users();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(role);

        return userRepository.save(user);
    }

    // ================= LOGIN =================
    public Users login(UserLoginDTO dto) {

        Users user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password")
                );

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return user;
    }
}
