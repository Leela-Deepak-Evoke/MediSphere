package com.deepak.MediSphere.model;
import java.time.LocalDateTime;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MedicalHistory {

    private String reason;
    private LocalDateTime time;
}