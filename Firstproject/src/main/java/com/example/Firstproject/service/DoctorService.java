package com.example.Firstproject.service;

import com.example.Firstproject.model.Doctor;
import com.example.Firstproject.model.DoctorSlot;
import com.example.Firstproject.model.User;
import com.example.Firstproject.repository.DoctorRepository;
import com.example.Firstproject.repository.DoctorSlotRepository;
import com.example.Firstproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DoctorSlotRepository doctorSlotRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    /**
     * Returns doctors matching the specialization. If none match
     * (e.g. AI suggested a specialist name that isn't in the DB yet),
     * falls back to all doctors so the patient always has someone to book.
     */
    public List<Doctor> getDoctorsBySpecialization(String specialization) {
        List<Doctor> matches = doctorRepository.findBySpecializationIgnoreCase(specialization);
        if (matches.isEmpty()) {
            return doctorRepository.findAll();
        }
        return matches;
    }

    public Optional<Doctor> getDoctorByUserId(Long userId) {
        return doctorRepository.findByUserId(userId);
    }

    /**
     * Called once, right after a doctor's first login, to turn their plain
     * User account into a bookable Doctor profile with a specialization.
     */
    public Doctor createProfile(Long userId, String specialization) {
        if (doctorRepository.findByUserId(userId).isPresent()) {
            throw new RuntimeException("Profile already exists for this doctor.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found (id=" + userId + ")"));

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization(specialization);
        doctor.setAvailable(true);
        return doctorRepository.save(doctor);
    }

    public List<DoctorSlot> getAvailableSlots(Long doctorId) {
        return doctorSlotRepository.findByDoctorIdAndBookedFalse(doctorId);
    }

    /**
     * All slots (booked + open) belonging to a doctor — used on their own
     * dashboard so they can see their full schedule, not just open slots.
     */
    public List<DoctorSlot> getAllSlotsForDoctor(Long doctorId) {
        return doctorSlotRepository.findByDoctorId(doctorId);
    }

    /**
     * Lets a doctor add one of their own free time slots from the dashboard,
     * instead of an admin inserting rows manually.
     */
    public DoctorSlot addSlot(Long doctorId, LocalDate date, LocalTime time) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found (id=" + doctorId + ")"));

        DoctorSlot slot = new DoctorSlot();
        slot.setDoctor(doctor);
        slot.setDate(date);
        slot.setTime(time);
        slot.setBooked(false);
        return doctorSlotRepository.save(slot);
    }

    public Doctor saveDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }
}
