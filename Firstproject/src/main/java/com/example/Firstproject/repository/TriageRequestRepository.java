package com.example.Firstproject.repository;

import com.example.Firstproject.model.TriageRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TriageRequestRepository extends JpaRepository<TriageRequest, Long> {
    List<TriageRequest> findByPatientId(Long patientId);
}
