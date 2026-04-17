package com.deepak.MediSphere.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.deepak.MediSphere.model.User;

public interface UserRepository extends MongoRepository<User,String>{
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
}
