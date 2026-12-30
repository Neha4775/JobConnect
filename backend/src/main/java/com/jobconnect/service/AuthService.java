
package com.jobconnect.service;

import com.jobconnect.model.LoginRequest;
import com.jobconnect.repository.CandidateRepository;
import com.jobconnect.repository.RecruiterRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final CandidateRepository candidateRepository;
    private final RecruiterRepository recruiterRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            CandidateRepository candidateRepository,
            RecruiterRepository recruiterRepository,
            PasswordEncoder passwordEncoder) {

        this.candidateRepository = candidateRepository;
        this.recruiterRepository = recruiterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, Object> login(LoginRequest request) {

    String email = request.getEmail();
    String password = request.getPassword();
    String role = request.getRole().toLowerCase();

    String storedPassword;
    Integer userId;

    if (role.equals("candidate")) {
        storedPassword = candidateRepository.findPasswordByEmail(email);
        userId = candidateRepository.findIdByEmail(email);

    } else if (role.equals("recruiter")) {
        storedPassword = recruiterRepository.findPasswordByEmail(email);
        userId = recruiterRepository.findIdByEmail(email);

    } else {
        throw new IllegalArgumentException("Invalid role");
    }

    if (storedPassword == null ||
        userId == null ||
        !passwordEncoder.matches(password, storedPassword)) {
        throw new IllegalArgumentException("Invalid email or password");
    }

    return Map.of(
        "message", "Login successful",
        "email", email,
        "role", role,
        "userId", userId
    );
}
}
