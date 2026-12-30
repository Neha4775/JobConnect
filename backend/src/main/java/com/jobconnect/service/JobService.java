
package com.jobconnect.service;

import com.jobconnect.model.Job;
import com.jobconnect.model.JobRequest;
import com.jobconnect.repository.JobRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public void postJob(JobRequest request) {

        Job job = new Job(
            request.getRecruiterId(),
            request.getJobTitle(),
            request.getCompanyName(),
            request.getLocation(),
            request.getJobType(),
            request.getSalary(),
            request.getDescription(),
            request.getRequirements()
        );

        jobRepository.save(job);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public List<Job> getJobsByRecruiter(int recruiterId) {
        return jobRepository.findByRecruiterId(recruiterId);
    }

    public Job getJobById(int jobId) {
        return jobRepository.findById(jobId);
    }

    public boolean updateJob(Job job) {

        return jobRepository.update(job) > 0;
    }

    public boolean deleteJob(int jobId, int recruiterId) {

        return jobRepository.delete(jobId, recruiterId) > 0;
    }


public List<Job> searchJobs(
        String keyword,
        String location,
        String jobType) {

    return jobRepository.searchJobs(
        keyword,
        location,
        jobType
    );
}

}
