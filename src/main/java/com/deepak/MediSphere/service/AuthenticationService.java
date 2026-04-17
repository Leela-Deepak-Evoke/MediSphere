package com.deepak.MediSphere.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.deepak.MediSphere.dto.UserDTO;
import com.deepak.MediSphere.exception.BadRequestException;
import com.deepak.MediSphere.exception.ResourceNotFoundException;
import com.deepak.MediSphere.exception.UnauthorizedException;
import com.deepak.MediSphere.model.User;
import com.deepak.MediSphere.repository.UserRepository;
import com.deepak.MediSphere.config.JwtUtil;

@Service
public class AuthenticationService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthenticationService(UserRepository userRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder,
            TokenBlacklistService tokenBlacklistService) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    // ✅ REGISTER
    public String register(UserDTO dto, String role) {

        try {

            if (dto == null) {
                throw new BadRequestException("User data cannot be null");
            }

            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new BadRequestException("User already exists");
            }

            if (role == null || role.trim().isEmpty()) {
                throw new BadRequestException("Role cannot be empty");
            }

            User user = User.builder()
                    .name(dto.getName())
                    .email(dto.getEmail().toLowerCase())
                    .password(passwordEncoder.encode(dto.getPassword()))
                    .role(role.toUpperCase())
                    .isActive(true)
                    .build();

            userRepository.save(user);

            return "User Successfully Created with Role as " + role.toUpperCase();

        } catch (BadRequestException e) {
            // rethrow custom validation errors as-is
            throw e;

        } catch (Exception e) {
            // log and wrap unexpected errors
            throw new RuntimeException("Unexpected error while registering user", e);
        }
    }

    // ✅ LOGIN
    public String login(String email, String password) {

        try {

            User user = userRepository.findByEmail(email.toLowerCase())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new BadRequestException("Invalid credentials");
            }

            String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
            return token;

        } catch (ResourceNotFoundException e) {
            throw e;

        } catch (BadRequestException e) {
            throw e;

        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during login", e);
        }
    }

    // ✅ LOGOUT (Stateless)
    public String logout(String token) {

        if (tokenBlacklistService.isBlacklisted(token)) {
            throw new UnauthorizedException("Token expired. Please login again.");
        }

        try {
            tokenBlacklistService.blacklistToken(token);
            return "Logged out successfully";

        } catch (Exception e) {
            throw new RuntimeException("Error during logout", e);
        }
    }
}