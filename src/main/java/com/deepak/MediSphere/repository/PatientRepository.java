package com.deepak.MediSphere.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.deepak.MediSphere.model.Patient;

public interface PatientRepository extends MongoRepository<Patient, String> {

    boolean existsByUserId(String userId);

    Optional<Patient> findByUserId(String userId);
}