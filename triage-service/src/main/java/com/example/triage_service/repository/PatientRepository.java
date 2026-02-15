package com.example.triage_service.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.example.triage_service.enitity.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    // Basic CRUD operations are already included here!
}