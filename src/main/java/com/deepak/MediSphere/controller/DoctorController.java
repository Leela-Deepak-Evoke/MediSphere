package com.deepak.MediSphere.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.deepak.MediSphere.model.Doctor;
import com.deepak.MediSphere.service.DoctorService;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // 🔧 Helper: Extract Role
    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");
    }

    // 🔧 Helper: Extract User Identity (email for now)
    private String extractUserId(Authentication authentication) {
        return authentication.getName(); // map to actual userId later
    }

    // ✅ CREATE DOCTOR (ADMIN ONLY)
    @PostMapping("/doctor/{userId}")
    public ResponseEntity<Doctor> createDoctor(
            @PathVariable String userId,
            @RequestBody Doctor doctorData,
            Authentication authentication) {

        String role = extractRole(authentication);

        Doctor created = doctorService.createDoctor(userId, doctorData, role);

        return ResponseEntity.status(201).body(created);
    }

    // ✅ GET ALL DOCTORS
    @GetMapping("/all")
    public ResponseEntity<List<Doctor>> getAllDoctors() {

        List<Doctor> doctors = doctorService.getAllDoctors();

        return ResponseEntity.ok(doctors);
    }

    // ✅ GET AVAILABLE DOCTORS
    @GetMapping("/available")
    public ResponseEntity<List<Doctor>> getAvailableDoctors() {

        List<Doctor> doctors = doctorService.getAvailableDoctors();

        return ResponseEntity.ok(doctors);
    }

    // ✅ GET DOCTOR BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable String id) {

        Doctor doctor = doctorService.getDoctorById(id);

        return ResponseEntity.ok(doctor);
    }

    // ✅ UPDATE AVAILABILITY (DOCTOR ONLY)
    @PutMapping("/availability")
    public ResponseEntity<Doctor> updateAvailability(
            @RequestParam boolean status,
            Authentication authentication) {

        String role = extractRole(authentication);
        String userId = extractUserId(authentication);

        Doctor updated = doctorService.updateAvailability(userId, status, role);

        return ResponseEntity.ok(updated);
    }

    // ✅ DELETE DOCTOR (ADMIN ONLY)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDoctor(
            @PathVariable String id,
            Authentication authentication) {

        String role = extractRole(authentication);

        doctorService.deleteDoctor(id, role);

        return ResponseEntity.ok("Doctor deleted successfully");
    }
}