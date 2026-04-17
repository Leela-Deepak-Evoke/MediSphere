package com.deepak.MediSphere.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection  = "doctors")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Doctor {
    @Id
    private String id;

    private String userId;

    private String specialization;

    private int experiencedYears;

    private String qualification;

    private boolean isAvailable;

    private LocalDateTime createdAt;

    private String name;

    private String profileUrl;

}
