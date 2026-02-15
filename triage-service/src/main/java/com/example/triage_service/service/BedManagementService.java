package com.example.triage_service.service;

import com.example.triage_service.enitity.Bed;
import com.example.triage_service.enitity.Bed.BedStatus;
import com.example.triage_service.enitity.Patient;
import com.example.triage_service.repository.BedRepository;
import com.example.triage_service.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BedManagementService {

    @Autowired
    private BedRepository bedRepository;

    @Autowired
    private PatientRepository patientRepository;

    /**
     * Assign an available bed to a patient based on bed type.
     * 
     * LOGIC:
     * 1. Search for available beds of the requested type (ER, ICU, etc.)
     * 2. Take the first available bed
     * 3. Mark it as OCCUPIED and link it to the patient
     * 4. Save the assignment
     * 
     * @param patient Patient to assign bed to
     * @param bedType Type of bed needed (e.g., "ER Bed", "ICU Bed")
     * @return true if bed was assigned, false if no beds available
     */
    public boolean assignBedToPatient(Patient patient, String bedType) {
        List<Bed> availableBeds = bedRepository.findByStatusAndBedType(BedStatus.AVAILABLE, bedType);
        
        if (availableBeds.isEmpty()) {
            return false; // No beds available
        }
        
        Bed assignedBed = availableBeds.get(0);
        assignedBed.assignToPatient(patient.getId());
        bedRepository.save(assignedBed);
        
        patient.setAssignedBed(assignedBed);
        patientRepository.save(patient);
        
        return true;
    }

    /**
     * Release a bed when patient is discharged.
     * 
     * CLEANUP LOGIC:
     * 1. Find the bed assigned to the patient
     * 2. Mark it as AVAILABLE (not occupied)
     * 3. Clear the patient ID from the bed
     * 4. Set discharge time on patient
     * 5. Save both entities
     * 
     * @param patientId Patient being discharged
     * @return true if bed was released, false if patient had no bed
     */
    public boolean releaseBedForPatient(Long patientId) {
        Optional<Bed> bedOptional = bedRepository.findByOccupiedByPatientId(patientId);
        
        if (bedOptional.isPresent()) {
            Bed bed = bedOptional.get();
            bed.release();
            bedRepository.save(bed);
            
            // Update patient discharge time
            Optional<Patient> patientOptional = patientRepository.findById(patientId);
            if (patientOptional.isPresent()) {
                Patient patient = patientOptional.get();
                patient.setDischargeTime(LocalDateTime.now());
                patientRepository.save(patient);
            }
            
            return true;
        }
        
        return false;
    }

    /**
     * Get available bed count for a specific bed type.
     * 
     * @param bedType Type of bed (e.g., "ER Bed")
     * @return Number of available beds of that type
     */
    public int getAvailableBedCount(String bedType) {
        return bedRepository.findByStatusAndBedType(BedStatus.AVAILABLE, bedType).size();
    }

    /**
     * Get all beds
     */
    public List<Bed> getAllBeds() {
        return bedRepository.findAll();
    }

    /**
     * Create a new bed (for hospital setup)
     */
    public Bed createBed(String bedNumber, String bedType, String location) {
        Bed bed = new Bed(bedNumber, bedType, location);
        return bedRepository.save(bed);
    }

    /**
     * Calculate wait time in minutes for a patient
     * 
     * WAIT TIME LOGIC:
     * - Started: When patient is admitted (admissionTime is set)
     * - Calculated: Current time - Admission time = Total minutes waited
     * - Cleared: When patient is discharged (discharge operation removes from table)
     * - Auto-sync: Each refresh calls this to get live wait time
     * 
     * @param patient Patient to calculate wait time for
     * @return Wait time in minutes
     */
    public long calculateWaitTimeInMinutes(Patient patient) {
        if (patient.getAdmissionTime() == null) {
            return 0;
        }
        
        LocalDateTime endTime = patient.getDischargeTime() != null ? 
                                patient.getDischargeTime() : LocalDateTime.now();
        
        return java.time.temporal.ChronoUnit.MINUTES.between(
            patient.getAdmissionTime(), 
            endTime
        );
    }
}
