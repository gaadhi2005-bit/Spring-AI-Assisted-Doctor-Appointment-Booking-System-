package com.example.Firstproject.service;

import com.example.Firstproject.model.TriageRequest;
import com.example.Firstproject.model.User;
import com.example.Firstproject.repository.TriageRequestRepository;
import com.example.Firstproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TriageService {

    @Autowired
    private TriageRequestRepository triageRequestRepository;

    @Autowired
    private UserRepository userRepository;

    public TriageRequest saveTriage(Long patientId, String symptomText,
                                     String specialist, String urgency,
                                     String aiSummary, boolean isEmergency) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found (id=" + patientId + ")"));

        TriageRequest triage = new TriageRequest();
        triage.setPatient(patient);
        triage.setSymptomText(symptomText);
        triage.setSuggestedSpecialist(specialist);
        triage.setUrgency(urgency);
        triage.setAiSummary(aiSummary);
        triage.setEmergency(isEmergency);

        return triageRequestRepository.save(triage);
    }
}
