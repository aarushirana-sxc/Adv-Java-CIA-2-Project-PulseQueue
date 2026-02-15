package com.example.triage_service.enitity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getCondition() {
		return condition;
	}
	public void setCondition(String condition) {
		this.condition = condition;
	}
	
	private String name;
    private String condition; 
    private LocalDateTime admissionTime = LocalDateTime.now();
    private LocalDateTime bedAssignedTime;     // When bed was assigned
    private LocalDateTime dischargeTime;       // Set when patient is discharged
    private String bedNumber;                  // Assigned bed number (e.g., "ER-001")
    // e.g., "Chest Pain", "Broken Arm"
    //private String status;    // "CRITICAL", "MODERATE", "STABLE"
    private int esiLevel; // 1 (Most Urgent) to 5 (Non-Urgent)
    
    // Simple bed tracking - true if bed is assigned
    private boolean bedAssigned = false;
    public int getEsiLevel() {
		return esiLevel;
	}
	public void setEsiLevel(int esiLevel) {
		this.esiLevel = esiLevel;
	}
	public LocalDateTime getAdmissionTime() {
		return admissionTime;
	}
	public void setAdmissionTime(LocalDateTime admissionTime) {
		this.admissionTime = admissionTime;
	}
	
	public LocalDateTime getBedAssignedTime() {
		return bedAssignedTime;
	}
	
	public void setBedAssignedTime(LocalDateTime bedAssignedTime) {
		this.bedAssignedTime = bedAssignedTime;
	}
	
	public String getBedNumber() {
		return bedNumber;
	}
	
	public void setBedNumber(String bedNumber) {
		this.bedNumber = bedNumber;
	}
	
	public LocalDateTime getDischargeTime() {
		return dischargeTime;
	}
	
	public void setDischargeTime(LocalDateTime dischargeTime) {
		this.dischargeTime = dischargeTime;
	}
	
	public boolean isBedAssigned() {
		return bedAssigned;
	}
	
	public void setBedAssigned(boolean bedAssigned) {
		this.bedAssigned = bedAssigned;
	}
	public void setAssignedBed(Bed assignedBed) {
		// TODO Auto-generated method stub
		
	}
	
    // We will use this later to track WHO admitted them
    // private String admittedBy; 
}