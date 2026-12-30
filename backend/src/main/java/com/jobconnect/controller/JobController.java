
package com.jobconnect.controller;

import com.jobconnect.model.Job;
import com.jobconnect.model.JobRequest;
import com.jobconnect.service.JobService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // Post job
    @PostMapping("/post")
    public ResponseEntity<Map<String, String>> postJob(
            @Valid @RequestBody JobRequest request) {

        jobService.postJob(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(Map.of("message", "Job posted successfully"));
    }

    // View all jobs
    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {

        return ResponseEntity.ok(jobService.getAllJobs());
    }

    // View jobs by recruiter
    @GetMapping("/recruiter/{recruiterId}")
    public ResponseEntity<List<Job>> getJobsByRecruiter(
            @PathVariable int recruiterId) {

        return ResponseEntity.ok(
            jobService.getJobsByRecruiter(recruiterId)
        );
    }

    // View job by ID
    @GetMapping("/{jobId}")
    public ResponseEntity<?> getJobById(
            @PathVariable int jobId) {

        Job job = jobService.getJobById(jobId);

        if (job == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(job);
    }

    // Update job
    @PutMapping("/{jobId}")
    public ResponseEntity<Map<String, String>> updateJob(
            @PathVariable int jobId,
            @RequestParam int recruiterId,
            @Valid @RequestBody JobRequest request) {

        Job job = new Job(
            recruiterId,
            request.getJobTitle(),
            request.getCompanyName(),
            request.getLocation(),
            request.getJobType(),
            request.getSalary(),
            request.getDescription(),
            request.getRequirements()
        );

        job.setJobId(jobId);

        boolean updated = jobService.updateJob(job);

        if (!updated) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
            Map.of("message", "Job updated successfully")
        );
    }

    // Delete job
    @DeleteMapping("/{jobId}")
    public ResponseEntity<Map<String, String>> deleteJob(
            @PathVariable int jobId,
            @RequestParam int recruiterId) {

        boolean deleted = jobService.deleteJob(jobId, recruiterId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
            Map.of("message", "Job deleted successfully")
        );
    }


    // Search and filter jobs
    @GetMapping("/search")
    public ResponseEntity<List<Job>> searchJobs(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String location,
            @RequestParam(defaultValue = "") String jobType) {

        return ResponseEntity.ok(
            jobService.searchJobs(keyword, location, jobType)
        );
    }

}
