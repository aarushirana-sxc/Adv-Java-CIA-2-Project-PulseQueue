package com.example.triage_service.repository;

import com.example.triage_service.enitity.Bed;
import com.example.triage_service.enitity.Bed.BedStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BedRepository extends JpaRepository<Bed, Long> {
    
    // Find available beds by type - Spring Data handles enum comparison
    List<Bed> findByStatusAndBedType(BedStatus status, String bedType);
    
    // Find a bed by bed number
    Optional<Bed> findByBedNumber(String bedNumber);
    
    // Find bed occupied by patient
    Optional<Bed> findByOccupiedByPatientId(Long patientId);
}
