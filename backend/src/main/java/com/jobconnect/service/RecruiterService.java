package com.jobconnect.service;

import com.jobconnect.model.Recruiter;
import com.jobconnect.model.RecruiterRequest;
import com.jobconnect.repository.RecruiterRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final PasswordEncoder passwordEncoder;

    public RecruiterService(
            RecruiterRepository recruiterRepository,
            PasswordEncoder passwordEncoder) {

        this.recruiterRepository = recruiterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerRecruiter(RecruiterRequest request) {

        if (recruiterRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                "Email is already registered"
            );
        }

        String encryptedPassword =
            passwordEncoder.encode(request.getPassword());

        Recruiter recruiter = new Recruiter(
            request.getCompanyName(),
            request.getRecruiterName(),
            request.getEmail(),
            encryptedPassword,
            request.getPhone()
        );

        recruiterRepository.save(recruiter);
    }
}
