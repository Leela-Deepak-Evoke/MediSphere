package com.deepak.MediSphere.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.deepak.MediSphere.exception.BadRequestException;
import com.deepak.MediSphere.exception.ResourceNotFoundException;
import com.deepak.MediSphere.exception.UnauthorizedException;
import com.deepak.MediSphere.model.Appointment;
import com.deepak.MediSphere.repository.AppointmentRepository;

@Service
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    // 🔐 Role Validators
    private void validateReceptionist(String role) {
        if (!"RECEPTIONIST".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only receptionist can perform this operation");
        }
    }

    private void validateDoctorOrReceptionist(String role) {
        if (!("DOCTOR".equalsIgnoreCase(role) || "RECEPTIONIST".equalsIgnoreCase(role))) {
            throw new UnauthorizedException("Only doctor or receptionist can update status");
        }
    }

    // ✅ CREATE APPOINTMENT (Receptionist Only)
    public Appointment createAppointment(Appointment request, String role) {

        validateReceptionist(role);

        if (request.getPatientId() == null || request.getDoctorId() == null) {
            throw new BadRequestException("PatientId and DoctorId are required");
        }

        // 🎯 Generate token number (per day)
        int tokenNumber = generateTokenNumber();

        Appointment appointment = Appointment.builder()
                .patientId(request.getPatientId())
                .doctorId(request.getDoctorId())
                .tokenNumber(tokenNumber)
                .status("WAITING")
                .appointmentTime(request.getAppointmentTime())
                .notes(request.getNotes())
                .createdAt(LocalDateTime.now())
                .build();

        Appointment saved = appointmentRepository.save(appointment);

        logger.info("Appointment created id={} token={}", saved.getId(), tokenNumber);

        return saved;
    }

    // 🎯 TOKEN GENERATION (Per Day)
    private int generateTokenNumber() {

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);

        int count = appointmentRepository.countByCreatedAtBetween(start, end);

        return count + 1;
    }

    // ✅ GET ALL APPOINTMENTS (Receptionist)
    public List<Appointment> getAllAppointments(String role) {

        validateReceptionist(role);

        return appointmentRepository.findAll();
    }

    // ✅ GET BY ID
    public Appointment getAppointmentById(String id, String role) {

        if (!("RECEPTIONIST".equalsIgnoreCase(role) || "DOCTOR".equalsIgnoreCase(role))) {
            throw new UnauthorizedException("Access denied");
        }

        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
    }

    // ✅ UPDATE STATUS (Doctor + Receptionist)
    public Appointment updateStatus(String id, String status, String role) {

        validateDoctorOrReceptionist(role);

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        // Validate status values
        if (!(status.equalsIgnoreCase("WAITING") ||
                status.equalsIgnoreCase("IN_CONSULTATION") ||
                status.equalsIgnoreCase("COMPLETED") ||
                status.equalsIgnoreCase("CANCELLED"))) {
            throw new BadRequestException("Invalid status value");
        }

        appointment.setStatus(status.toUpperCase());
        

        Appointment updated = appointmentRepository.save(appointment);

        logger.info("Appointment status updated id={} status={}", id, status);

        return updated;
    }

    // ✅ GET APPOINTMENTS BY DOCTOR (Doctor View)
    public List<Appointment> getAppointmentsByDoctor(String doctorId, String role) {

        if (!"DOCTOR".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only doctor can view their appointments");
        }

        return appointmentRepository.findByDoctorId(doctorId);
    }

    // ✅ DELETE APPOINTMENT (Receptionist Only)
    public void deleteAppointment(String id, String role) {

        validateReceptionist(role);

        appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        appointmentRepository.deleteById(id);

        logger.info("Appointment deleted id={}", id);
    }
}