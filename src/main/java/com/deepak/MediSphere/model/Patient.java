package com.deepak.MediSphere.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection="patients")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Patient {

    @Id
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
