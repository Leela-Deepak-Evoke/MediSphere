package com.deepak.MediSphere.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private String id;
    private String name;
    private String email;
    private String password;

    private String role; // Admin, Doctor, Receptionist, Patient

    private boolean isActive;

    private String phoneNumber;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
