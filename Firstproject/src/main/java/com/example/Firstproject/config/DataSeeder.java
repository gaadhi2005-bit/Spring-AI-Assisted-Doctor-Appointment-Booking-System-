package com.example.Firstproject.config;

import com.example.Firstproject.model.*;
import com.example.Firstproject.repository.DoctorRepository;
import com.example.Firstproject.repository.DoctorSlotRepository;
import com.example.Firstproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Runs once on startup. If there are no doctors yet, it creates a few demo
 * doctors (one per specialization) with open slots for the next few days.
 *
 * Why this exists: the original "can't book appointment" bug was ultimately
 * caused by the doctors/doctor_slots tables being empty (the earlier manual
 * SQL insert failed with a foreign key error), so the doctors page had
 * nothing to show and nothing to book. This guarantees there's always at
 * least one bookable doctor for every specialization the AI can suggest.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorSlotRepository doctorSlotRepository;

    @Value("${app.seed-demo-data:false}")
    private boolean seedDemoData;

    public DataSeeder(UserRepository userRepository,
                       DoctorRepository doctorRepository,
                       DoctorSlotRepository doctorSlotRepository) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.doctorSlotRepository = doctorSlotRepository;
    }

    @Override
    public void run(String... args) {
        if (!seedDemoData) {
            return; // doctors now set up their own profile + slots after login
        }
        if (doctorRepository.count() > 0) {
            return; // already seeded, don't duplicate
        }

        String[] specializations = {
                "General Physician", "ENT", "Cardiologist", "Dermatologist",
                "Orthopedic", "Neurologist", "Gastroenterologist"
        };

        for (String spec : specializations) {
            User user = new User();
            user.setName("Dr. " + spec.replace(" ", ""));
            user.setEmail(spec.toLowerCase().replace(" ", "") + "@docbook.com");
            user.setPassword("doctor123");
            user.setRole(Role.DOCTOR);
            user = userRepository.save(user);

            Doctor doctor = new Doctor();
            doctor.setUser(user);
            doctor.setSpecialization(spec);
            doctor.setAvailable(true);
            doctor = doctorRepository.save(doctor);

            // A few open slots over the next 3 days
            LocalTime[] times = { LocalTime.of(10, 0), LocalTime.of(13, 0), LocalTime.of(16, 0) };
            for (int day = 1; day <= 3; day++) {
                for (LocalTime time : times) {
                    DoctorSlot slot = new DoctorSlot();
                    slot.setDoctor(doctor);
                    slot.setDate(LocalDate.now().plusDays(day));
                    slot.setTime(time);
                    slot.setBooked(false);
                    doctorSlotRepository.save(slot);
                }
            }
        }

        System.out.println("=== DataSeeder: created " + specializations.length + " demo doctors with slots ===");
        System.out.println("=== Doctor login password for all seeded doctors: doctor123 ===");
    }
}
