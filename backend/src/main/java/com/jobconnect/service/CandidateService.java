package com.jobconnect.service;

import com.jobconnect.model.Candidate;
import com.jobconnect.model.CandidateRequest;
import com.jobconnect.repository.CandidateRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final PasswordEncoder passwordEncoder;

    public CandidateService(
            CandidateRepository candidateRepository,
            PasswordEncoder passwordEncoder) {

        this.candidateRepository = candidateRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerCandidate(CandidateRequest request) {

        if (candidateRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                "Email is already registered"
            );
        }

        String encryptedPassword =
            passwordEncoder.encode(request.getPassword());

        Candidate candidate = new Candidate(
            request.getFullName(),
            request.getEmail(),
            encryptedPassword,
            request.getPhone(),
            request.getSkills()
        );

        candidateRepository.save(candidate);
    }
}