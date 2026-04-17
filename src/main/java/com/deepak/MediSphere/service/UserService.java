package com.deepak.MediSphere.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.deepak.MediSphere.dto.UserDTO;
import com.deepak.MediSphere.exception.BadRequestException;
import com.deepak.MediSphere.exception.DuplicateResourceException;
import com.deepak.MediSphere.exception.ResourceNotFoundException;
import com.deepak.MediSphere.model.User;
import com.deepak.MediSphere.repository.UserRepository;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    // Allowed roles (simple guard; can be moved to enum)
    private static final List<String> ALLOWED_ROLES =
            List.of("ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT");

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    // ✅ CREATE USER
    public User createUser(UserDTO userDTO, String role){

        if (userDTO == null) {
            throw new BadRequestException("User data cannot be null");
        }

        String name = safeTrim(userDTO.getName());
        String email = normalizeEmail(userDTO.getEmail());
        String password = safeTrim(userDTO.getPassword());
        String normalizedRole = normalizeRole(role);

        if (name == null || name.isEmpty()) {
            throw new BadRequestException("Name is required");
        }

        if (email == null || email.isEmpty()) {
            throw new BadRequestException("Email is required");
        }

        if (password == null || password.isEmpty()) {
            throw new BadRequestException("Password is required");
        }

        if (!ALLOWED_ROLES.contains(normalizedRole)) {
            throw new BadRequestException("Invalid role: " + role);
        }

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User already exists with email: " + email);
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .password(password) // 🔐 Replace with BCrypt later
                .phoneNumber(safeTrim(userDTO.getPhoneNumber()))
                .role(normalizedRole)
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);

        logger.info("User created successfully with id={}, role={}, email={}",
                savedUser.getId(), savedUser.getRole(), savedUser.getEmail());

        return savedUser;
    }

    // ✅ GET ALL USERS (optionally filter active only)
    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    // ✅ GET USER BY ID
    public User getUserById(String id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.isActive()) {
            throw new BadRequestException("User is inactive with id: " + id);
        }

        return user;
    }

    // ✅ UPDATE USER
    public User updateUser(String id, UserDTO userDTO){

        if (userDTO == null) {
            throw new BadRequestException("User data cannot be null");
        }

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!existingUser.isActive()) {
            throw new BadRequestException("Cannot update inactive user with id: " + id);
        }

        // Name
        String name = safeTrim(userDTO.getName());
        if (name != null && !name.isEmpty()) {
            existingUser.setName(name);
        }

        // Phone
        if (userDTO.getPhoneNumber() != null) {
            existingUser.setPhoneNumber(safeTrim(userDTO.getPhoneNumber()));
        }

        // Password
        String password = safeTrim(userDTO.getPassword());
        if (password != null && !password.isEmpty()) {
            existingUser.setPassword(password); // 🔐 hash later
        }

        // (Optional) Prevent email change or validate uniqueness if you allow it
        if (userDTO.getEmail() != null) {
            String newEmail = normalizeEmail(userDTO.getEmail());
            if (!newEmail.equals(existingUser.getEmail())) {
                // If you allow change, ensure uniqueness
                if (userRepository.existsByEmail(newEmail)) {
                    throw new DuplicateResourceException("Email already in use: " + newEmail);
                }
                existingUser.setEmail(newEmail);
            }
        }


        User updatedUser = userRepository.save(existingUser);

        logger.info("User updated successfully with id={}", updatedUser.getId());

        return updatedUser;
    }

    // ✅ DELETE USER (Soft Delete)
    public void deleteUser(String id){

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.isActive()) {
            throw new BadRequestException("User already inactive with id: " + id);
        }

        user.setActive(false);
        

        userRepository.save(user);

        logger.info("User deactivated successfully with id={}", id);
    }

    // ------------------ helpers ------------------

    private String safeTrim(String val) {
        return val == null ? null : val.trim();
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String normalizeRole(String role) {
        return role == null ? null : role.trim().toUpperCase();
    }
}