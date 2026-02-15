package com.example.resource_service.controller;

import com.example.resource_service.entity.HospitalResource;
import com.example.resource_service.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    @Autowired
    private ResourceRepository repository;

    /**
     * Initialize default ER Beds (run once)
     */
    @GetMapping("/init")
    public String initializeDefaultResources() {
        // Check if already initialized
        if (repository.findByResourceName("ER Bed").isPresent()) {
            return "Resources already initialized";
        }
        
        // Create ER Beds
        HospitalResource erBeds = new HospitalResource();
        erBeds.setResourceName("ER Bed");
        erBeds.setTotalCount(10);
        erBeds.setAvailableCount(10);
        repository.save(erBeds);
        
        return "✓ Resources initialized: 10 ER Beds available";
    }

    @GetMapping("/check/{name}")
    public boolean isAvailable(@PathVariable String name) {
        return repository.findByResourceName(name)
                .map(r -> r.getAvailableCount() > 0)
                .orElse(false);
    }

    @GetMapping("/count/{name}")
    public int getAvailableCount(@PathVariable String name) {
        return repository.findByResourceName(name)
                .map(r -> r.getAvailableCount())
                .orElse(0);
    }

    /**
     * Get all resources with their counts
     */
    @GetMapping("/all")
    public List<HospitalResource> getAllResources() {
        return repository.findAll();
    }

    // Manual setup: Add a resource
    @PostMapping("/add")
    public HospitalResource addResource(@RequestBody HospitalResource resource) {
        return repository.save(resource);
    }
    @PostMapping("/occupy/{name}")
    public boolean occupyBed(@PathVariable String name) {
        return repository.findByResourceName(name).map(r -> {
            // VALIDATION: Ensure availableCount doesn't go below 0
            if (r.getAvailableCount() > 0) {
                int newCount = r.getAvailableCount() - 1;
                if (newCount >= 0) {  // Extra safety check
                    r.setAvailableCount(newCount);
                    repository.save(r);
                    return true;
                }
            }
            return false;
        }).orElse(false);
    }

    @DeleteMapping("/free/{name}")
    public boolean freeBed(@PathVariable String name) {
        return repository.findByResourceName(name).map(r -> {
            // VALIDATION: Ensure availableCount never exceeds totalCount
            if (r.getAvailableCount() < r.getTotalCount()) {
                int newCount = r.getAvailableCount() + 1;
                // Extra safety: cap at totalCount if something went wrong
                if (newCount <= r.getTotalCount()) {
                    r.setAvailableCount(newCount);
                    repository.save(r);
                    return true;
                }
            }
            // If already at max capacity, don't increment (prevent data corruption)
            return false;
        }).orElse(false);
    }
    
    /**
     * Fix corrupted data: Ensure availableCount <= totalCount
     */
    @PostMapping("/fix/{name}")
    public String fixResourceCount(@PathVariable String name) {
        return repository.findByResourceName(name).map(r -> {
            if (r.getAvailableCount() > r.getTotalCount()) {
                r.setAvailableCount(r.getTotalCount());
                repository.save(r);
                return "✓ FIXED: " + name + " | Available: " + r.getAvailableCount() + " / Total: " + r.getTotalCount();
            }
            return "OK: " + name + " | Available: " + r.getAvailableCount() + " / Total: " + r.getTotalCount();
        }).orElse("Resource not found");
    }
    
    /**
     * Reset resource to default state (all beds available)
     */
    @PostMapping("/reset/{name}")
    public String resetResource(@PathVariable String name) {
        return repository.findByResourceName(name).map(r -> {
            r.setAvailableCount(r.getTotalCount());
            repository.save(r);
            return "✓ RESET: " + name + " | Available beds set to: " + r.getTotalCount();
        }).orElse("Resource not found");
    }
    
    /**
     * Check and report consistency of all resources
     */
    @GetMapping("/consistency-check")
    public String checkConsistency() {
        var allResources = repository.findAll();
        StringBuilder report = new StringBuilder();
        report.append("📊 DATABASE CONSISTENCY REPORT\n");
        report.append("=".repeat(50)).append("\n");
        
        boolean hasIssues = false;
        int totalResources = allResources.size();
        int corruptedCount = 0;
        
        for (HospitalResource r : allResources) {
            boolean isCorrupted = r.getAvailableCount() > r.getTotalCount() || 
                                 r.getAvailableCount() < 0 || 
                                 r.getTotalCount() < 0;
            if (isCorrupted) {
                hasIssues = true;
                corruptedCount++;
                report.append("❌ CORRUPTED: ").append(r.getResourceName())
                    .append(" | Available: ").append(r.getAvailableCount())
                    .append(" / Total: ").append(r.getTotalCount()).append("\n");
            } else {
                report.append("✓ OK: ").append(r.getResourceName())
                    .append(" | Available: ").append(r.getAvailableCount())
                    .append(" / Total: ").append(r.getTotalCount()).append("\n");
            }
        }
        
        report.append("=".repeat(50)).append("\n");
        report.append("Summary: ").append(totalResources - corruptedCount).append("/").append(totalResources)
            .append(" resources are consistent\n");
        
        if (hasIssues) {
            report.append("⚠️  FOUND ").append(corruptedCount).append(" CORRUPTED RECORD(S)\n");
            report.append("Run POST /api/resources/fix/{name} to repair individual resources\n");
            report.append("Or POST /api/resources/fix-all to repair all corrupted records\n");
        } else {
            report.append("✓ All resources are consistent!\n");
        }
        
        return report.toString();
    }
    
    /**
     * Fix all corrupted resources at once
     */
    @PostMapping("/fix-all")
    public String fixAllResources() {
        var allResources = repository.findAll();
        StringBuilder report = new StringBuilder();
        report.append("🔧 FIXING ALL CORRUPTED RESOURCES\n");
        report.append("=".repeat(50)).append("\n");
        
        int fixedCount = 0;
        for (HospitalResource r : allResources) {
            boolean wasCorrupted = r.getAvailableCount() > r.getTotalCount();
            if (wasCorrupted) {
                r.setAvailableCount(r.getTotalCount());
                repository.save(r);
                fixedCount++;
                report.append("✓ FIXED: ").append(r.getResourceName())
                    .append(" -> Available: ").append(r.getAvailableCount())
                    .append(" / Total: ").append(r.getTotalCount()).append("\n");
            }
        }
        
        report.append("=".repeat(50)).append("\n");
        report.append("Fixed ").append(fixedCount).append(" resource(s)\n");
        
        return report.toString();
    }
}
