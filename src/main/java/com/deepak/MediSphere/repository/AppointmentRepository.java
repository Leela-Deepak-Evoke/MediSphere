package com.deepak.MediSphere.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.deepak.MediSphere.model.Appointment;

public interface AppointmentRepository extends MongoRepository<Appointment, String> {

    List<Appointment> findByDoctorId(String doctorId);

    List<Appointment> findByPatientId(String patientId);

    List<Appointment> findByStatus(String status);

    int countByCreatedAtBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
}