package com.deepak.MediSphere.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentDTO {
    
    private String id;

    
    private String patientId;
    private String doctorId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer tokenNumber;

    private String status;

    private LocalDateTime appointmentTime;

    private List<String> notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
