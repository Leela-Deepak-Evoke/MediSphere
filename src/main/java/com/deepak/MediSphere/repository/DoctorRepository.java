package com.deepak.MediSphere.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.deepak.MediSphere.model.Doctor;

public interface DoctorRepository extends MongoRepository<Doctor, String> {

    Optional<Doctor> findByUserId(String userId);

    boolean existsByUserId(String userId);
}