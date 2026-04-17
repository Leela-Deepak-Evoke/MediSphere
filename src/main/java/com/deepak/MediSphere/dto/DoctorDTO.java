package com.deepak.MediSphere.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DoctorDTO {
    
    private String id;

    private List<String> userId;

    private String specialization;

    private int experiencedYears;

    private String qualification;

    private boolean isAvailable;

    private LocalDateTime createdAt;

    private String name;

    private String profileUrl;
}
