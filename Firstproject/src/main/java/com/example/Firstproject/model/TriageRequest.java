package com.example.Firstproject.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "triage_requests")
@Data
public class TriageRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private User patient;

    @Column(length = 1000)
    private String symptomText;

    private String suggestedSpecialist;
    private String urgency;

    @Column(length = 1000)
    private String aiSummary;

    @Column(name = "is_emergency")
    private boolean emergency = false;

    private LocalDateTime createdAt = LocalDateTime.now();
}
