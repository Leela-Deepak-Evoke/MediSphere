package com.deepak.MediSphere.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.deepak.MediSphere.exception.BadRequestException;
import com.deepak.MediSphere.exception.DuplicateResourceException;
import com.deepak.MediSphere.exception.ResourceNotFoundException;
import com.deepak.MediSphere.exception.UnauthorizedException;
import com.deepak.MediSphere.model.Doctor;
import com.deepak.MediSphere.model.User;
import com.deepak.MediSphere.repository.DoctorRepository;
import com.deepak.MediSphere.repository.UserRepository;

@Service
public class DoctorService {

    private static final Logger logger = LoggerFactory.getLogger(DoctorService.class);

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorService(DoctorRepository doctorRepository, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    // 🔐 Role Validators
    private void validateAdmin(String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only admin can perform this operation");
        }
    }

    private void validateDoctor(String role) {
        if (!"DOCTOR".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only doctor can perform this operation");
        }
    }

    // ✅ CREATE DOCTOR (ADMIN ONLY)
    public Doctor createDoctor(String userId, Doctor doctorData, String role) {

        validateAdmin(role);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        final String docName = "Dr." + user.getName();

        // Ensure user is doctor
        if (!"DOCTOR".equalsIgnoreCase(user.getRole())) {
            throw new BadRequestException("User must have DOCTOR role");
        }

        // Prevent duplicate doctor
        if (doctorRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Doctor already exists for this user");
        }

        Doctor doctor = Doctor.builder()
                .userId(userId)
                .name(docName)
                .specialization(doctorData.getSpecialization())
                .experiencedYears(doctorData.getExperiencedYears())
                .qualification(doctorData.getQualification())
                .isAvailable(doctorData.isAvailable())
                .createdAt(LocalDateTime.now())
                .profileUrl(doctorData.getProfileUrl())
                .build();

        Doctor saved = doctorRepository.save(doctor);

        logger.info("Doctor created with id={} for userId={}", saved.getId(), userId);

        return saved;
    }

    // ✅ GET ALL DOCTORS (ADMIN / RECEPTIONIST USE CASE)
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    // ✅ GET ACTIVE DOCTORS (for Receptionist)
    public List<Doctor> getAvailableDoctors() {
        return doctorRepository.findAll()
                .stream()
                .filter(Doctor::isAvailable)
                .toList();
    }

    // ✅ GET DOCTOR BY ID
    public Doctor getDoctorById(String id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
    }

    // ✅ UPDATE AVAILABILITY (DOCTOR ONLY)
    public Doctor updateAvailability(String userId, boolean status, String role) {

        validateDoctor(role);

        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found for userId: " + userId));

        doctor.setAvailable(status);

        Doctor updated = doctorRepository.save(doctor);

        logger.info("Doctor availability updated userId={} status={}", userId, status);

        return updated;
    }

    // ✅ DELETE DOCTOR (ADMIN ONLY)
    public void deleteDoctor(String id, String role) {

        validateAdmin(role);

        doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        doctorRepository.deleteById(id);

        logger.info("Doctor deleted with id={}", id);
    }
}