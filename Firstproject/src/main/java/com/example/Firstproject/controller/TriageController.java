package com.example.Firstproject.controller;

import com.example.Firstproject.model.TriageRequest;
import com.example.Firstproject.service.TriageAiService;
import com.example.Firstproject.service.TriageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/triage")
public class TriageController {

    @Autowired
    private TriageAiService triageAiService;

    @Autowired
    private TriageService triageService;

    @PostMapping("/analyze")
    public ResponseEntity<Map<String, String>> analyze(@RequestParam String symptoms) {
        Map<String, String> result = triageAiService.analyzeSymptoms(symptoms);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submit(
            @RequestParam Long patientId,
            @RequestParam String symptoms) {
        try {
            Map<String, String> aiResult = triageAiService.analyzeSymptoms(symptoms);

            TriageRequest saved = triageService.saveTriage(
                    patientId,
                    symptoms,
                    aiResult.get("suggestedSpecialist"),
                    aiResult.get("urgency"),
                    aiResult.get("aiSummary"),
                    Boolean.parseBoolean(aiResult.get("isEmergency"))
            );

            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
