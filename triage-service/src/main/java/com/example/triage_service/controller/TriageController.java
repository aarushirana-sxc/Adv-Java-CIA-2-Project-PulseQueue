package com.example.triage_service.controller;


import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.triage_service.client.ResourceClient;
import java.time.LocalDateTime;
import com.example.triage_service.config.RabbitMQConfig;
import com.example.triage_service.enitity.Patient;
import com.example.triage_service.enitity.Bed;
import com.example.triage_service.repository.PatientRepository;
import com.example.triage_service.service.BedManagementService;
import com.example.triage_service.service.BedAssignmentService;
@RestController
@RequestMapping("/api/triage")
public class TriageController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate; 
    
    @Autowired
    private ResourceClient resourceClient;
    
    // <--- The Messenger

    @Autowired
    private BedManagementService bedManagementService;

    @Autowired
    private BedAssignmentService bedAssignmentService;
    
    @GetMapping("/init")
    public String initializeSystem() {
        try {
            // Initialize beds in Resource Service
            String result = resourceClient.initializeResources();
            return result;
        } catch (Exception e) {
            return "Error initializing: " + e.getMessage();
        }
    }
    
    @GetMapping("/fix")
    public String fixResourceCount() {
        try {
            // Fix bed count if corrupted (availableCount > totalCount)
            String result = resourceClient.fixResourceCount("ER Bed");
            return result;
        } catch (Exception e) {
            return "Error fixing: " + e.getMessage();
        }
    }
    
    @GetMapping("/reset")
    public String resetBeds() {
        try {
            // Reset beds to all available (same as init)
            String result = resourceClient.resetResource("ER Bed");
            return result;
        } catch (Exception e) {
            return "Error resetting: " + e.getMessage();
        }
    }
    
    @GetMapping("/status")
    public String getResourceStatus() {
        try {
            // Check resource status
            String status = resourceClient.getStatus("ER Bed");
            return status;
        } catch (Exception e) {
            return "Error checking status: " + e.getMessage();
        }
    }
    
    @GetMapping("/all")
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
    
    @PostMapping("/admit")
    public Patient admitPatient(@RequestBody Patient patient) {
        // 1. Set the current time
        patient.setAdmissionTime(LocalDateTime.now());

        // 2. Check if bed is available from Resource Service
        boolean bedAvailable = resourceClient.isAvailable("ER Bed");
        
        // 3. Save patient 
        Patient saved = patientRepository.save(patient);
        
        if (bedAvailable) {
            // 4. Occupy the bed and assign bed number
            resourceClient.occupyBed("ER Bed");
            bedAssignmentService.assignBedToPatient(saved);
        }

        // 5. Notify
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, 
            "PRIORITY " + patient.getEsiLevel() + " ALERT: " + patient.getName() + 
            (bedAvailable ? " - Bed assigned: " + saved.getBedNumber() : " - NO BED AVAILABLE (waiting)"));
        
        return saved;
    }

    @GetMapping("/beds")
    public int getAvailableBeds() {
        // This calls the Resource Service for you!
        try {
            // Return the actual count of available ER Beds
            return resourceClient.getAvailableBedCount("ER Bed");
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Get all resources (bed types) with their counts
     * Shows available/total for all resource types
     */
    @GetMapping("/resources/all")
    public java.util.List<com.example.triage_service.dto.ResourceDTO> getAllResources() {
        try {
            return resourceClient.getAllResources();
        } catch (Exception e) {
            return java.util.Collections.emptyList();
        }
    }

    /**
     * Check consistency of all resources in database
     */
    @GetMapping("/resources/check-consistency")
    public String checkResourceConsistency() {
        try {
            // Get all resources from Resource Service
            var resources = resourceClient.getAllResources();
            StringBuilder report = new StringBuilder();
            report.append("🔍 RESOURCE DATABASE CHECK\n");
            report.append("=".repeat(60)).append("\n");
            
            int totalIssues = 0;
            for (var resource : resources) {
                boolean isCorrupted = resource.getAvailableCount() > resource.getTotalCount();
                if (isCorrupted) {
                    totalIssues++;
                    report.append("❌ CORRUPTED: ").append(resource.getResourceName())
                        .append(" | Available: ").append(resource.getAvailableCount())
                        .append(" / Total: ").append(resource.getTotalCount()).append("\n");
                } else {
                    report.append("✓ OK: ").append(resource.getResourceName())
                        .append(" | Available: ").append(resource.getAvailableCount())
                        .append(" / Total: ").append(resource.getTotalCount()).append("\n");
                }
            }
            
            report.append("=".repeat(60)).append("\n");
            if (totalIssues > 0) {
                report.append("⚠️  Found ").append(totalIssues).append(" corrupted resource(s)\n");
                report.append("Run POST /api/triage/fix-all-beds to auto-repair\n");
            } else {
                report.append("✓ All resources are consistent!\n");
            }
            
            return report.toString();
        } catch (Exception e) {
            return "Error checking resources: " + e.getMessage();
        }
    }

    /**
     * Auto-fix all corrupted resources in one call
     */
    @PostMapping("/fix-all-beds")
    public String fixAllCorruptedResources() {
        try {
            var resources = resourceClient.getAllResources();
            StringBuilder report = new StringBuilder();
            report.append("🔧 AUTO-FIXING ALL CORRUPTED RESOURCES\n");
            report.append("=".repeat(60)).append("\n");
            
            int fixedCount = 0;
            for (var resource : resources) {
                if (resource.getAvailableCount() > resource.getTotalCount()) {
                    resourceClient.fixResourceCount(resource.getResourceName());
                    fixedCount++;
                    report.append("✓ FIXED: ").append(resource.getResourceName())
                        .append(" -> Available: ").append(resource.getTotalCount())
                        .append(" / Total: ").append(resource.getTotalCount()).append("\n");
                }
            }
            
            report.append("=".repeat(60)).append("\n");
            report.append("✓ Fixed ").append(fixedCount).append(" resource(s) successfully\n");
            
            return report.toString();
        } catch (Exception e) {
            return "Error fixing resources: " + e.getMessage();
        }
    }

    /**
     * Get all beds and their current status
     */
    @GetMapping("/beds/all")
    public List<Bed> getAllBeds() {
        return bedManagementService.getAllBeds();
    }

    @PostMapping("/assign-bed/{patientId}")
    public String assignBedToWaitingPatient(@PathVariable Long patientId) {
        try {
            // Find waiting patient
            Patient patient = patientRepository.findById(patientId).orElse(null);
            if (patient == null) {
                return "Patient not found";
            }
            
            if (patient.isBedAssigned()) {
                return "Patient already has a bed";
            }
            
            // Check if bed available
            if (!resourceClient.isAvailable("ER Bed")) {
                return "No beds available";
            }
            
            // Assign bed
            resourceClient.occupyBed("ER Bed");
            bedAssignmentService.assignBedToPatient(patient);
            
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, 
                "BED ASSIGNED: " + patient.getName() + " (ESI " + patient.getEsiLevel() + ") assigned bed " + patient.getBedNumber());
            
            return "Bed assigned: " + patient.getBedNumber();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @DeleteMapping("/discharge/{patientId}")
    public String dischargePatient(@PathVariable Long patientId) {
        try {
            // 1. Find patient
            Patient patient = patientRepository.findById(patientId).orElse(null);
            if (patient == null) {
                return "Patient not found";
            }
            
            // 2. If bed was assigned, free it
            if (patient.isBedAssigned()) {
                resourceClient.freeBed("ER Bed");
            }
            
            // 3. Notify discharge
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, 
                "✓ DISCHARGE: " + patient.getName() + " has been discharged. Bed " + patient.getBedNumber() + " is now available.");
            
            // 4. Remove patient from tracking table
            patientRepository.deleteById(patientId);
            
            return "Patient discharged successfully";
        } catch (Exception e) {
            return "Error discharging patient: " + e.getMessage();
        }
    }
}