
package com.jobconnect.controller;

import com.jobconnect.model.Application;
import com.jobconnect.model.ApplicationRequest;
import com.jobconnect.model.ApplicationStatusRequest;
import com.jobconnect.service.ApplicationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Candidate applies for a job
    @PostMapping("/apply")
    public ResponseEntity<?> applyForJob(
            @Valid @RequestBody ApplicationRequest request) {

        try {
            applicationService.applyForJob(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Application submitted successfully"));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", exception.getMessage()));
        }
    }

    // Candidate views their applications
    @GetMapping("/candidate/{candidateId}")
    public ResponseEntity<List<Application>> getCandidateApplications(
            @PathVariable int candidateId) {

        return ResponseEntity.ok(
            applicationService.getCandidateApplications(candidateId)
        );
    }

    // Recruiter views applications for a job
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<Application>> getJobApplications(
            @PathVariable int jobId) {

        return ResponseEntity.ok(
            applicationService.getJobApplications(jobId)
        );
    }

    // Recruiter updates application status
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable int applicationId,
            @Valid @RequestBody ApplicationStatusRequest request) {

        try {
            applicationService.updateApplicationStatus(
                applicationId, request.getStatus()
            );

            return ResponseEntity.ok(
                Map.of("message", "Application status updated successfully")
            );

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
        }
    }
}
