package com.example.Firstproject.controller;

import com.example.Firstproject.model.Appointment;
import com.example.Firstproject.model.AppointmentStatus;
import com.example.Firstproject.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/book")
    public ResponseEntity<?> book(
            @RequestParam Long triageRequestId,
            @RequestParam Long doctorId,
            @RequestParam Long slotId) {
        try {
            Appointment appt = appointmentService.bookAppointment(triageRequestId, doctorId, slotId);
            return ResponseEntity.ok(appt);
        } catch (RuntimeException e) {
            // Previously this bubbled up as an opaque 500 error which is why
            // booking silently failed on the frontend. Now the real reason
            // (slot already booked, triage missing, etc.) is returned so the
            // page can show a clear alert instead of nothing happening.
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * NOTE: the doctor dashboard sends the logged-in doctor's USER id here
     * (that's what's stored in localStorage after login), so this looks up
     * appointments by the doctor's linked user id, not the Doctor row id.
     */
    @GetMapping("/doctor/{doctorUserId}")
    public List<Appointment> getByDoctor(@PathVariable Long doctorUserId) {
        return appointmentService.getAppointmentsByDoctorUserId(doctorUserId);
    }

    @GetMapping("/patient/{patientId}")
    public List<Appointment> getByPatient(@PathVariable Long patientId) {
        return appointmentService.getAppointmentsByPatient(patientId);
    }

    @PutMapping("/{appointmentId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long appointmentId,
            @RequestParam AppointmentStatus status) {
        try {
            return ResponseEntity.ok(appointmentService.updateStatus(appointmentId, status));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
