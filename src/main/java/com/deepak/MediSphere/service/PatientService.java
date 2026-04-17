package com.deepak.MediSphere.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.deepak.MediSphere.exception.BadRequestException;
import com.deepak.MediSphere.exception.DuplicateResourceException;
import com.deepak.MediSphere.exception.ResourceNotFoundException;
import com.deepak.MediSphere.exception.UnauthorizedException;
import com.deepak.MediSphere.model.MedicalHistory;
import com.deepak.MediSphere.model.Patient;
import com.deepak.MediSphere.model.User;
import com.deepak.MediSphere.repository.PatientRepository;
import com.deepak.MediSphere.repository.UserRepository;

@Service
public class PatientService {

    private static final Logger logger = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientService(PatientRepository patientRepository, UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    // 🔐 Common Role Check
    private void validateReceptionist(String role) {
        if (!"RECEPTIONIST".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only receptionist can perform this operation");
        }
    }

    // ✅ CREATE PATIENT FROM USER
    public Patient createPatientFromUser(String userId, Patient patientData, String role) {

        validateReceptionist(role);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Ensure user role is PATIENT
        if (!"PATIENT".equalsIgnoreCase(user.getRole())) {
            throw new BadRequestException("Only users with PATIENT role can be converted");
        }

        // Prevent duplicate patient
        if (patientRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Patient already exists for this user");
        }

        List<MedicalHistory> history = new ArrayList<>();

        if (patientData.getMedicalHistory() != null) {

            for (MedicalHistory mh : patientData.getMedicalHistory()) {
                history.add(
                        MedicalHistory.builder()
                                .reason(mh.getReason()) // from user
                                .time(LocalDateTime.now()) // auto-set
                                .build());
            }
        }

        Patient patient = Patient.builder()
                .name(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .userId(user.getId())
                .age(patientData.getAge())
                .gender(patientData.getGender())
                .address(patientData.getAddress())
                .medicalHistory(history)
                .refImgUrl(patientData.getRefImgUrl())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Patient saved = patientRepository.save(patient);

        logger.info("Patient created with id={} from userId={}", saved.getId(), userId);

        return saved;
    }

    // ✅ GET ALL PATIENTS
    public List<Patient> getAllPatients(String role) {

        validateReceptionist(role);

        return patientRepository.findAll();
    }

    // ✅ GET PATIENT BY ID
    public Patient getPatientById(String id, String role) {

        validateReceptionist(role);

        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
    }

    // ✅ UPDATE PATIENT
    public Patient updatePatient(String id, Patient updatedData, String role) {

        validateReceptionist(role);

        Patient existing = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        if (updatedData.getName() != null) {
            existing.setName(updatedData.getName());
        }

        if (updatedData.getAge() > 0) {
            existing.setAge(updatedData.getAge());
        }

        if (updatedData.getGender() != null) {
            existing.setGender(updatedData.getGender());
        }

        if (updatedData.getPhoneNumber() != null) {
            existing.setPhoneNumber(updatedData.getPhoneNumber());
        }

        if (updatedData.getAddress() != null) {
            existing.setAddress(updatedData.getAddress());
        }

        if (updatedData.getMedicalHistory() != null) {
            existing.setMedicalHistory(updatedData.getMedicalHistory());
        }

        Patient updated = patientRepository.save(existing);

        logger.info("Patient updated with id={}", id);

        return updated;
    }

    // ✅ DELETE PATIENT
    public void deletePatient(String id, String role) {

        validateReceptionist(role);

        patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        patientRepository.deleteById(id);

        logger.info("Patient deleted with id={}", id);
    }
}