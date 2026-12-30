package com.jobconnect.controller;

import com.jobconnect.model.RecruiterRequest;
import com.jobconnect.service.RecruiterService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recruiters")
public class RecruiterController {

    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerRecruiter(
            @Valid @RequestBody RecruiterRequest request) {

        try {

            recruiterService.registerRecruiter(request);

            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                    "message",
                    "Recruiter registered successfully"
                ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {

        return ResponseEntity.ok(
            "Recruiter API is working!"
        );
    }
}