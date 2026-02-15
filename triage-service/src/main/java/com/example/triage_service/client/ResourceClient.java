package com.example.triage_service.client;

import com.example.triage_service.dto.ResourceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.List;

@FeignClient(name = "resource-service")
public interface ResourceClient {
    
    // Initialize resources
    @GetMapping("/api/resources/init")
    String initializeResources();

    // Check availability
    @GetMapping("/api/resources/check/{name}")
    boolean isAvailable(@PathVariable("name") String name);

    // Get available bed count
    @GetMapping("/api/resources/count/{name}")
    int getAvailableBedCount(@PathVariable("name") String name);

    // Get all resources
    @GetMapping("/api/resources/all")
    List<ResourceDTO> getAllResources();

    // NEW: Occupy a bed (Must be POST!)
    @PostMapping("/api/resources/occupy/{name}")
    boolean occupyBed(@PathVariable("name") String name);

    // Free a bed (DELETE)
    @DeleteMapping("/api/resources/free/{name}")
    boolean freeBed(@PathVariable("name") String name);
    
    // Fix corrupted count (if availableCount > totalCount)
    @PostMapping("/api/resources/fix/{name}")
    String fixResourceCount(@PathVariable("name") String name);
    
    // Reset resource to default state
    @PostMapping("/api/resources/reset/{name}")
    String resetResource(@PathVariable("name") String name);
    
    // Get resource status
    @GetMapping("/api/resources/status/{name}")
    String getStatus(@PathVariable("name") String name);
}