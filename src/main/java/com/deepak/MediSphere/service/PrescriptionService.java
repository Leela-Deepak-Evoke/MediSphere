package com.deepak.MediSphere.service;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.deepak.MediSphere.exception.BadRequestException;
import com.deepak.MediSphere.exception.ResourceNotFoundException;
import com.deepak.MediSphere.exception.UnauthorizedException;
import com.deepak.MediSphere.model.Prescription;
import com.deepak.MediSphere.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    private static final Logger logger = LoggerFactory.getLogger(PrescriptionService.class);

    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    // ✅ CREATE PRESCRIPTION (Doctor Only)
    public Prescription createPrescription(Prescription prescription, String role, String doctorId) {

        if (!"DOCTOR".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only doctors can create prescriptions");
        }

        if (prescription.getPatientId() == null || prescription.getAppointmentId() == null) {
            throw new BadRequestException("PatientId and AppointmentId are required");
        }

        // Prevent duplicate prescription for same appointment
        if (prescriptionRepository.findByAppointmentId(prescription.getAppointmentId()).isPresent()) {
            throw new BadRequestException("Prescription already exists for this appointment");
        }

        prescription.setDoctorId(doctorId);

        Prescription saved = prescriptionRepository.save(prescription);

        logger.info("Prescription created with id={} by doctor={}", saved.getId(), doctorId);

        return saved;
    }

    // ✅ GET ALL PRESCRIPTIONS BY DOCTOR
    public List<Prescription> getPrescriptionsByDoctor(String role, String doctorId) {

        if (!"DOCTOR".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only doctors can view prescriptions");
        }

        return prescriptionRepository.findByDoctorId(doctorId);
    }

    // ✅ GET PRESCRIPTION BY ID
    public Prescription getPrescriptionById(String id, String role, String doctorId) {

        if (!"DOCTOR".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only doctors can access prescriptions");
        }

        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + id));

        if (!prescription.getDoctorId().equals(doctorId)) {
            throw new UnauthorizedException("You are not allowed to view this prescription");
        }

        return prescription;
    }

    // ✅ UPDATE PRESCRIPTION
    public Prescription updatePrescription(String id, Prescription updatedData, String role, String doctorId) {

        if (!"DOCTOR".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only doctors can update prescriptions");
        }

        Prescription existing = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + id));

        if (!existing.getDoctorId().equals(doctorId)) {
            throw new UnauthorizedException("You cannot update this prescription");
        }

        if (updatedData.getDiagnosis() != null) {
            existing.setDiagnosis(updatedData.getDiagnosis());
        }

        if (updatedData.getMedicines() != null) {
            existing.setMedicines(updatedData.getMedicines());
        }

        if (updatedData.getInstructions() != null) {
            existing.setInstructions(updatedData.getInstructions());
        }

        Prescription updated = prescriptionRepository.save(existing);

        logger.info("Prescription updated with id={} by doctor={}", id, doctorId);

        return updated;
    }

    // ✅ DELETE PRESCRIPTION
    public void deletePrescription(String id, String role, String doctorId) {

        if (!"DOCTOR".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only doctors can delete prescriptions");
        }

        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + id));

        if (!prescription.getDoctorId().equals(doctorId)) {
            throw new UnauthorizedException("You cannot delete this prescription");
        }

        prescriptionRepository.deleteById(id);

        logger.info("Prescription deleted with id={} by doctor={}", id, doctorId);
    }
}