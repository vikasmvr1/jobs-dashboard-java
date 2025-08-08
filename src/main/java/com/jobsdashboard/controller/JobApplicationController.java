package com.jobsdashboard.controller;

import com.jobsdashboard.model.EmailConfig;
import com.jobsdashboard.model.JobApplication;
import com.jobsdashboard.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api")
public class JobApplicationController {

    @Autowired
    private EmailService emailService;

    private final Map<String, JobApplication> applications = new ConcurrentHashMap<>();

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "healthy"));
    }

    @PostMapping("/scan-emails")
    public ResponseEntity<?> scanEmails(@RequestBody EmailConfig config) {
        try {
            List<JobApplication> newApplications = emailService.scanEmails(config);
            
            for (JobApplication app : newApplications) {
                applications.put(app.getId(), app);
            }
            
            return ResponseEntity.ok(Map.of(
                "message", "Email scan completed successfully",
                "applications_found", newApplications.size(),
                "applications", newApplications
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Email authentication failed: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/applications")
    public ResponseEntity<List<JobApplication>> getApplications() {
        return ResponseEntity.ok(new ArrayList<>(applications.values()));
    }

    @PutMapping("/applications/{id}")
    public ResponseEntity<?> updateApplication(@PathVariable String id, @RequestBody Map<String, String> updates) {
        JobApplication app = applications.get(id);
        if (app == null) {
            return ResponseEntity.notFound().build();
        }

        if (updates.containsKey("status")) {
            app.setStatus(updates.get("status"));
        }

        applications.put(id, app);
        return ResponseEntity.ok(app);
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<?> deleteApplication(@PathVariable String id) {
        JobApplication removed = applications.remove(id);
        if (removed == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("message", "Application deleted successfully"));
    }
}
