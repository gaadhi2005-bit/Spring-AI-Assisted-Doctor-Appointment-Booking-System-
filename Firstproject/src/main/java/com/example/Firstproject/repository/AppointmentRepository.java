package com.example.Firstproject.repository;

import com.example.Firstproject.model.Appointment;
import com.example.Firstproject.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByDoctor_UserId(Long doctorUserId);
    List<Appointment> findByTriageRequest_PatientId(Long patientId);
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status);
}
