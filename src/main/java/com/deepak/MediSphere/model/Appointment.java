package com.deepak.MediSphere.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

@Document(collection = "appointments")
public class Appointment {
    @Id
    private String id;

    @Field(name = "MediSphere_PatientID")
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
