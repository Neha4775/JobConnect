package com.jobconnect.controller;

import com.jobconnect.model.CandidateRequest;
import com.jobconnect.service.CandidateService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerCandidate(
            @Valid @RequestBody CandidateRequest request) {

        try {

            candidateService.registerCandidate(request);

            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                    "message",
                    "Candidate registered successfully"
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
            "Candidate API is working!"
        );
    }
}