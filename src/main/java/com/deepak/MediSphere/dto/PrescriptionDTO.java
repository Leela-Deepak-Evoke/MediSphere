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

public class PrescriptionDTO {
    private String id;

    private String patientId;

    private String doctorId;

    private String appointmentId;

    private String diagnosis;

    private List<String> medicines;

    private List<String> instructions;

    private LocalDateTime createdAt;
}
