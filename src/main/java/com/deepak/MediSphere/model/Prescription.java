package com.deepak.MediSphere.model;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

@Document(collection = "perscriptions")
public class Prescription {
    
    @Id
    private String id;

    private String patientId;

    private String doctorId;

    private String appointmentId;

    private String diagnosis;

    private List<String> medicines;

    private List<String> instructions;

}
