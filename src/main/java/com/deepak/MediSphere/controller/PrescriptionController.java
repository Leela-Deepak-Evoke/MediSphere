package com.deepak.MediSphere.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.deepak.MediSphere.model.Prescription;
import com.deepak.MediSphere.service.PrescriptionService;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    // 🔧 Helper Methods to Extract JWT Data
    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");
    }

    private String extractDoctorId(Authentication authentication) {
        // Assuming email is stored as username
        return authentication.getName(); // ideally map to doctorId later
    }

    // ✅ CREATE PRESCRIPTION
    @PostMapping("/create")
    public ResponseEntity<Prescription> createPrescription(
            @RequestBody Prescription prescription,
            Authentication authentication) {

        String role = extractRole(authentication);
        String doctorId = extractDoctorId(authentication);

        Prescription created = prescriptionService.createPrescription(prescription, role, doctorId);

        return ResponseEntity.status(201).body(created);
    }

    // ✅ GET ALL PRESCRIPTIONS (Doctor)
    @GetMapping("/all")
    public ResponseEntity<List<Prescription>> getPrescriptions(Authentication authentication) {

        String role = extractRole(authentication);
        String doctorId = extractDoctorId(authentication);

        List<Prescription> prescriptions =
                prescriptionService.getPrescriptionsByDoctor(role, doctorId);

        return ResponseEntity.ok(prescriptions);
    }

    // ✅ GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Prescription> getPrescriptionById(
            @PathVariable String id,
            Authentication authentication) {

        String role = extractRole(authentication);
        String doctorId = extractDoctorId(authentication);

        Prescription prescription =
                prescriptionService.getPrescriptionById(id, role, doctorId);

        return ResponseEntity.ok(prescription);
    }

    // ✅ UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Prescription> updatePrescription(
            @PathVariable String id,
            @RequestBody Prescription updatedData,
            Authentication authentication) {

        String role = extractRole(authentication);
        String doctorId = extractDoctorId(authentication);

        Prescription updated =
                prescriptionService.updatePrescription(id, updatedData, role, doctorId);

        return ResponseEntity.ok(updated);
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePrescription(
            @PathVariable String id,
            Authentication authentication) {

        String role = extractRole(authentication);
        String doctorId = extractDoctorId(authentication);

        prescriptionService.deletePrescription(id, role, doctorId);

        return ResponseEntity.ok("Prescription deleted successfully");
    }
}