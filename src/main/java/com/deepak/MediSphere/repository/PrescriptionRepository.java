package com.deepak.MediSphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.deepak.MediSphere.model.Prescription;

public interface PrescriptionRepository extends MongoRepository<Prescription, String> {

    List<Prescription> findByDoctorId(String doctorId);

    List<Prescription> findByPatientId(String patientId);

    Optional<Prescription> findByAppointmentId(String appointmentId);
}