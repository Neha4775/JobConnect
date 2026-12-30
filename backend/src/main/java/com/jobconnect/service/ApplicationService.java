
package com.jobconnect.service;

import com.jobconnect.model.Application;
import com.jobconnect.model.ApplicationRequest;
import com.jobconnect.repository.ApplicationRepository;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public void applyForJob(ApplicationRequest request) {

        Application application = new Application();

        application.setJobId(request.getJobId());
        application.setCandidateId(request.getCandidateId());
        application.setResumePath(request.getResumePath());
        application.setStatus("PENDING");

        try {
            applicationRepository.apply(application);
        } catch (DuplicateKeyException exception) {
            throw new IllegalArgumentException(
                "You have already applied for this job."
            );
        }
    }

    public List<Application> getCandidateApplications(int candidateId) {
        return applicationRepository.findByCandidateId(candidateId);
    }

    public List<Application> getJobApplications(int jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    public void updateApplicationStatus(int applicationId, String status) {

        int updatedRows = applicationRepository.updateStatus(
            applicationId, status
        );

        if (updatedRows == 0) {
            throw new IllegalArgumentException("Application not found.");
        }
    }
}
