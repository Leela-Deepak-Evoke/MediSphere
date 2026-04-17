package com.deepak.MediSphere.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.deepak.MediSphere.model.Appointment;
import com.deepak.MediSphere.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // 🔧 Extract Role from JWT
    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");
    }

    // 🔧 Extract User Identity (currently email)
    private String extractUserId(Authentication authentication) {
        return authentication.getName(); // map to doctorId later
    }

    // ✅ CREATE APPOINTMENT (Receptionist)
    @PostMapping("/appointment")
    public ResponseEntity<Appointment> createAppointment(
            @RequestBody Appointment request,
            Authentication authentication) {

        String role = extractRole(authentication);

        Appointment created = appointmentService.createAppointment(request, role);

        return ResponseEntity.status(201).body(created);
    }

    // ✅ GET ALL APPOINTMENTS (Receptionist)
    @GetMapping("/all")
    public ResponseEntity<List<Appointment>> getAllAppointments(Authentication authentication) {

        String role = extractRole(authentication);

        List<Appointment> appointments = appointmentService.getAllAppointments(role);

        return ResponseEntity.ok(appointments);
    }

    // ✅ GET BY ID (Doctor / Receptionist)
    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(
            @PathVariable String id,
            Authentication authentication) {

        String role = extractRole(authentication);

        Appointment appointment = appointmentService.getAppointmentById(id, role);

        return ResponseEntity.ok(appointment);
    }

    // ✅ UPDATE STATUS (Doctor + Receptionist)
    @PutMapping("/{id}/status")
    public ResponseEntity<Appointment> updateStatus(
            @PathVariable String id,
            @RequestParam String status,
            Authentication authentication) {

        String role = extractRole(authentication);

        Appointment updated = appointmentService.updateStatus(id, status, role);

        return ResponseEntity.ok(updated);
    }

    // ✅ GET APPOINTMENTS BY DOCTOR (Doctor only)
    @GetMapping("/my")
    public ResponseEntity<List<Appointment>> getMyAppointments(Authentication authentication) {

        String role = extractRole(authentication);
        String doctorId = extractUserId(authentication);

        List<Appointment> appointments =
                appointmentService.getAppointmentsByDoctor(doctorId, role);

        return ResponseEntity.ok(appointments);
    }

    // ✅ DELETE APPOINTMENT (Receptionist)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAppointment(
            @PathVariable String id,
            Authentication authentication) {

        String role = extractRole(authentication);

        appointmentService.deleteAppointment(id, role);

        return ResponseEntity.ok("Appointment deleted successfully");
    }
}