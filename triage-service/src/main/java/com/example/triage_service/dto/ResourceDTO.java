package com.example.triage_service.dto;

/**
 * Data Transfer Object for Resource information from Resource Service
 */
public class ResourceDTO {
    private Long id;
    private String resourceName;
    private int totalCount;
    private int availableCount;

    public ResourceDTO() {}

    public ResourceDTO(Long id, String resourceName, int totalCount, int availableCount) {
        this.id = id;
        this.resourceName = resourceName;
        this.totalCount = totalCount;
        this.availableCount = availableCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getAvailableCount() {
        return availableCount;
    }

    public void setAvailableCount(int availableCount) {
        this.availableCount = availableCount;
    }

    @Override
    public String toString() {
        return resourceName + " | Available: " + availableCount + " / Total: " + totalCount;
    }
}
