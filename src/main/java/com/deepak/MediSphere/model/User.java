package com.deepak.MediSphere.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    private String id;
    @Field(name = "MediSphere_User")
    private String name;
    private String email;
    private String password;

    private String role; // Admin, Doctor, Receptionist, Patient

    private boolean isActive;

    private String phoneNumber;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
