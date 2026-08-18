package com.rikkeiacademy.crm.controller;

import com.rikkeiacademy.crm.dto.IncidentExtraction;
import com.rikkeiacademy.crm.entity.IncidentReport;
import com.rikkeiacademy.crm.service.IncidentExtractionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {

    private final IncidentExtractionService service;

    public IncidentController(IncidentExtractionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> createIncident(@RequestBody IncidentExtraction extraction) {
        try {
            IncidentReport report = service.processExtraction(extraction);
            return ResponseEntity.status(HttpStatus.CREATED).body(report);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/format")
    public ResponseEntity<String> getFormatInstructions() {
        return ResponseEntity.ok(service.getFormatInstructions());
    }
}
