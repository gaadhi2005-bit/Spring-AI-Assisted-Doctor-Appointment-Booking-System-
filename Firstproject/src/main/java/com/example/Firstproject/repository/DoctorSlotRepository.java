package com.example.Firstproject.repository;

import com.example.Firstproject.model.DoctorSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorSlotRepository extends JpaRepository<DoctorSlot, Long> {
    List<DoctorSlot> findByDoctorIdAndBookedFalse(Long doctorId);
    List<DoctorSlot> findByDoctor_SpecializationIgnoreCaseAndBookedFalse(String specialization);
    List<DoctorSlot> findByDoctorId(Long doctorId);
}
