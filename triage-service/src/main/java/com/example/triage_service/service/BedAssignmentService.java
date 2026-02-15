package com.example.triage_service.service;

import com.example.triage_service.enitity.Patient;
import com.example.triage_service.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class BedAssignmentService {

    @Autowired
    private PatientRepository patientRepository;
    
    private static final AtomicInteger bedCounter = new AtomicInteger(0);

    /**
     * Get next available bed number
     */
    public String getNextBedNumber() {
        int bedNum = bedCounter.incrementAndGet();
        if (bedNum > 10) {
            bedCounter.set(1);
            bedNum = 1;
        }
        return "ER-" + String.format("%03d", bedNum);
    }

    /**
     * Find the best waiting patient to assign a freed bed to.
     * 
     * PRIORITY LOGIC:
     * 1. Filter patients WITHOUT beds (bedAssigned = false)
     * 2. Sort by ESI level (1 = highest priority)
     * 3. If same ESI level, sort by longest wait time
     * 4. Return the first match (best candidate)
     * 
     * Example:
     * - Patient A: ESI 1, waited 5 min
     * - Patient B: ESI 1, waited 10 min  ← PICK THIS (longest wait)
     * - Patient C: ESI 2, waited 30 min
     * 
     * @return Patient who should get the bed, or empty if all have beds
     */
    public Optional<Patient> findBestWaitingPatient() {
        // Get all patients without beds
        List<Patient> waitingPatients = patientRepository.findAll().stream()
                .filter(p -> !p.isBedAssigned())
                .toList();
        
        if (waitingPatients.isEmpty()) {
            return Optional.empty(); // No one waiting
        }
        
        // Sort by:
        // 1. ESI Level (lower = higher priority, so sort ascending)
        // 2. Admission time (earlier = longer wait, so sort ascending)
        Patient bestMatch = waitingPatients.stream()
                .min((a, b) -> {
                    // First compare ESI level (1 is most urgent)
                    if (a.getEsiLevel() != b.getEsiLevel()) {
                        return Integer.compare(a.getEsiLevel(), b.getEsiLevel());
                    }
                    // If same ESI, compare admission time (longer wait = earlier admission)
                    return a.getAdmissionTime().compareTo(b.getAdmissionTime());
                })
                .orElse(null);
        
        return Optional.ofNullable(bestMatch);
    }

    /**
     * Assign a bed to the given patient.
     * Sets bedAssigned = true and records bedAssignedTime
     * Assigns a bed number (ER-001, ER-002, etc.)
     * 
     * @param patient Patient to assign bed to
     */
    public void assignBedToPatient(Patient patient) {
        patient.setBedAssigned(true);
        patient.setBedAssignedTime(LocalDateTime.now());
        patient.setBedNumber(getNextBedNumber());  // Assign bed number
        patientRepository.save(patient);
    }

    /**
     * Check if we should reassign beds (steal from low ESI to save high ESI).
     * 
     * REASSIGNMENT LOGIC:
     * - If a HIGH ESI patient (1-2) is waiting and a LOW ESI patient (4-5) has a bed
     * - Can steal the bed and reassign the low ESI to waiting list
     * 
     * @return Patient to reassign (highest ESI in bed), or empty if no reassignment needed
     */
    public Optional<Patient> findPatientToReassign() {
        List<Patient> waitingPatients = patientRepository.findAll().stream()
                .filter(p -> !p.isBedAssigned())
                .toList();
        
        if (waitingPatients.isEmpty()) {
            return Optional.empty();
        }
        
        // Get the best waiting patient (highest urgency)
        Optional<Patient> bestWaiting = waitingPatients.stream()
                .min((a, b) -> {
                    if (a.getEsiLevel() != b.getEsiLevel()) {
                        return Integer.compare(a.getEsiLevel(), b.getEsiLevel());
                    }
                    return a.getAdmissionTime().compareTo(b.getAdmissionTime());
                });
        
        if (bestWaiting.isEmpty() || bestWaiting.get().getEsiLevel() > 2) {
            return Optional.empty(); // Only reassign if waiting patient is ESI 1 or 2
        }
        
        int bestWaitingESI = bestWaiting.get().getEsiLevel();
        
        // Find a patient WITH a bed who is low ESI (4 or 5)
        Optional<Patient> candidateToRemove = patientRepository.findAll().stream()
                .filter(p -> p.isBedAssigned() && p.getEsiLevel() >= 4)
                .min((a, b) -> {
                    // Remove the one with LOWEST urgency (highest number)
                    if (a.getEsiLevel() != b.getEsiLevel()) {
                        return Integer.compare(b.getEsiLevel(), a.getEsiLevel()); // Reverse (5 before 4)
                    }
                    // If same level, remove the one who waited shortest (most recent)
                    return b.getBedAssignedTime().compareTo(a.getBedAssignedTime());
                });
        
        return candidateToRemove;
    }

    /**
     * Reassign bed: Remove from patient A, give to patient B
     * 
     * @param patientToRemove Patient to take bed from
     * @param patientToAssign Patient to give bed to
     */
    public void reassignBed(Patient patientToRemove, Patient patientToAssign) {
        // Steal the bed number from the removed patient
        String stolenBedNumber = patientToRemove.getBedNumber();
        
        // Remove bed from low-priority patient
        patientToRemove.setBedAssigned(false);
        patientToRemove.setBedAssignedTime(null);
        patientToRemove.setBedNumber(null);
        patientRepository.save(patientToRemove);
        
        // Assign stolen bed to high-priority patient
        patientToAssign.setBedAssigned(true);
        patientToAssign.setBedAssignedTime(LocalDateTime.now());
        patientToAssign.setBedNumber(stolenBedNumber);  // Give the same bed number
        patientRepository.save(patientToAssign);
    }
}
