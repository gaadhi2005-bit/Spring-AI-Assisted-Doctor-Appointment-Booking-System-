package com.example.Firstproject.controller;

import com.example.Firstproject.model.Doctor;
import com.example.Firstproject.model.DoctorSlot;
import com.example.Firstproject.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping
    public List<Doctor> getAllDoctors() {
        return doctorService.getAllDoctors();
    }

    @GetMapping("/specialization/{spec}")
    public List<Doctor> getBySpecialization(@PathVariable String spec) {
        return doctorService.getDoctorsBySpecialization(spec);
    }

    @GetMapping("/{doctorId}/slots")
    public List<DoctorSlot> getAvailableSlots(@PathVariable Long doctorId) {
        return doctorService.getAvailableSlots(doctorId);
    }

    @GetMapping("/{doctorId}/all-slots")
    public List<DoctorSlot> getAllSlots(@PathVariable Long doctorId) {
        return doctorService.getAllSlotsForDoctor(doctorId);
    }

    /**
     * Used right after a doctor logs in, to check whether they've already
     * set up their specialization. 200 = profile exists, 404 = needs setup.
     */
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<?> getByUserId(@PathVariable Long userId) {
        return doctorService.getDoctorByUserId(userId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * One-time setup: turns a doctor's plain account into a bookable
     * Doctor profile with a chosen specialization.
     */
    @PostMapping("/setup")
    public ResponseEntity<?> setupProfile(@RequestParam Long userId,
                                           @RequestParam String specialization) {
        try {
            return ResponseEntity.ok(doctorService.createProfile(userId, specialization));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Lets a logged-in doctor add one of their own free time slots
     * (replaces the old admin-only "insert a slot manually" approach).
     */
    @PostMapping("/{doctorId}/slots")
    public ResponseEntity<?> addSlot(@PathVariable Long doctorId,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                      @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime time) {
        try {
            return ResponseEntity.ok(doctorService.addSlot(doctorId, date, time));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
