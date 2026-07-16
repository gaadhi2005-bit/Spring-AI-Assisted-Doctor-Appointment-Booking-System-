package com.example.Firstproject.service;

import com.example.Firstproject.model.*;
import com.example.Firstproject.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorSlotRepository doctorSlotRepository;

    @Autowired
    private TriageRequestRepository triageRequestRepository;

    /**
     * Books an appointment. Fixes the earlier "can't book appointment" bug by:
     *  - wrapping everything in one @Transactional unit so lazy fields
     *    (slot.getDoctor()) don't fail after the session closes
     *  - checking the slot isn't already booked instead of silently overwriting it
     *  - throwing clear, readable error messages instead of generic 500s
     */
    @Transactional
    public Appointment bookAppointment(Long triageRequestId, Long doctorId, Long slotId) {
        DoctorSlot slot = doctorSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found (id=" + slotId + ")"));

        if (slot.isBooked()) {
            throw new RuntimeException("This slot is already booked. Please choose another slot.");
        }

        if (slot.getDoctor() == null || !slot.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException("Slot does not belong to the selected doctor.");
        }

        TriageRequest triage = triageRequestRepository.findById(triageRequestId)
                .orElseThrow(() -> new RuntimeException("Triage request not found (id=" + triageRequestId + "). Please analyze your symptoms again."));

        slot.setBooked(true);
        doctorSlotRepository.save(slot);

        Appointment appointment = new Appointment();
        appointment.setTriageRequest(triage);
        appointment.setDoctor(slot.getDoctor());
        appointment.setSlot(slot);
        appointment.setStatus(AppointmentStatus.PENDING);

        return appointmentRepository.save(appointment);
    }

    @Transactional
    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    /**
     * Doctors log in with their USER id (from the users table), not the
     * Doctor entity id. This looks appointments up by the doctor's user id
     * so the dashboard actually finds their appointments.
     */
    @Transactional
    public List<Appointment> getAppointmentsByDoctorUserId(Long doctorUserId) {
        return appointmentRepository.findByDoctor_UserId(doctorUserId);
    }

    @Transactional
    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByTriageRequest_PatientId(patientId);
    }

    @Transactional
    public Appointment updateStatus(Long appointmentId, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }
}
