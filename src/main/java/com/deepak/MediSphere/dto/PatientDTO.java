package com.deepak.MediSphere.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.deepak.MediSphere.model.MedicalHistory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class PatientDTO {
    private String id;

    private String name;
    private int age;
    private String gender;

    private String phoneNumber;
    private String address;

    private List<MedicalHistory> medicalHistory;

    private String userId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String refImgUrl;
}
