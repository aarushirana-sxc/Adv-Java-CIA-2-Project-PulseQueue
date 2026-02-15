package com.example.triage_service.enitity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "beds")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bedNumber;      // e.g., "ER-001", "ICU-005"
    private String bedType;        // e.g., "ER Bed", "ICU Bed", "Trauma Bed"
    private String location;       // e.g., "Floor 2, Section A"
    
    @Enumerated(EnumType.STRING)
    private BedStatus status;      // AVAILABLE, OCCUPIED, MAINTENANCE
    
    private Long occupiedByPatientId;  // null if available, patient ID if occupied
    
    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getBedType() {
		return bedType;
	}

	public void setBedType(String bedType) {
		this.bedType = bedType;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public BedStatus getStatus() {
		return status;
	}

	public void setStatus(BedStatus status) {
		this.status = status;
	}

	public Long getOccupiedByPatientId() {
		return occupiedByPatientId;
	}

	public void setOccupiedByPatientId(Long occupiedByPatientId) {
		this.occupiedByPatientId = occupiedByPatientId;
	}

	public enum BedStatus {
        AVAILABLE, OCCUPIED, MAINTENANCE
    }
    
    // Constructors
    public Bed(String bedNumber, String bedType, String location) {
        this.setBedNumber(bedNumber);
        this.bedType = bedType;
        this.location = location;
        this.status = BedStatus.AVAILABLE;
        this.occupiedByPatientId = null;
    }
    
    // Helper methods
    public boolean isAvailable() {
        return status == BedStatus.AVAILABLE;
    }
    
    public void assignToPatient(Long patientId) {
        this.occupiedByPatientId = patientId;
        this.status = BedStatus.OCCUPIED;
    }
    
    public void release() {
        this.occupiedByPatientId = null;
        this.status = BedStatus.AVAILABLE;
    }

	public String getBedNumber() {
		return bedNumber;
	}

	public void setBedNumber(String bedNumber) {
		this.bedNumber = bedNumber;
	}
}
