package com.example.resource_service.repository;

import com.example.resource_service.entity.HospitalResource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ResourceRepository extends JpaRepository<HospitalResource, Long> {
    Optional<HospitalResource> findByResourceName(String resourceName);
}