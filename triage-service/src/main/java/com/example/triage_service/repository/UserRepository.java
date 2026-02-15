package com.example.triage_service.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.triage_service.enitity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    // This magic method writes the SQL query for you automatically
    Optional<User> findByUsername(String username);
}