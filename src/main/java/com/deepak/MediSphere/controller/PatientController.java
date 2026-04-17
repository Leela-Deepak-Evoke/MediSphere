package com.deepak.MediSphere.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.deepak.MediSphere.model.Patient;
import com.deepak.MediSphere.service.PatientService;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // 🔧 Helper to extract role from JWT
    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");
    }

    // ✅ CREATE PATIENT FROM USER
    @PostMapping("/from-user/{userId}")
    public ResponseEntity<Patient> createPatientFromUser(
            @PathVariable String userId,
            @RequestBody Patient patientData,
            Authentication authentication) {

        String role = extractRole(authentication);

        Patient created = patientService.createPatientFromUser(userId, patientData, role);

        return ResponseEntity.status(201).body(created);
    }

    // ✅ GET ALL PATIENTS
    @GetMapping("/all")
    public ResponseEntity<List<Patient>> getAllPatients(Authentication authentication) {

        String role = extractRole(authentication);

        List<Patient> patients = patientService.getAllPatients(role);

        return ResponseEntity.ok(patients);
    }

    // ✅ GET PATIENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(
            @PathVariable String id,
            Authentication authentication) {

        String role = extractRole(authentication);

        Patient patient = patientService.getPatientById(id, role);

        return ResponseEntity.ok(patient);
    }

    // ✅ UPDATE PATIENT
    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(
            @PathVariable String id,
            @RequestBody Patient updatedData,
            Authentication authentication) {

        String role = extractRole(authentication);

        Patient updated = patientService.updatePatient(id, updatedData, role);

        return ResponseEntity.ok(updated);
    }

    // ✅ DELETE PATIENT
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatient(
            @PathVariable String id,
            Authentication authentication) {

        String role = extractRole(authentication);

        patientService.deletePatient(id, role);

        return ResponseEntity.ok("Patient deleted successfully");
    }
}