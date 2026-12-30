
package com.jobconnect.repository;

import com.jobconnect.model.Job;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JobRepository {

    private final JdbcTemplate jdbcTemplate;

    public JobRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Post a new job
    public void save(Job job) {

        String sql = """
                INSERT INTO jobs
                (recruiter_id, job_title, company_name,
                 location, job_type, salary, description, requirements)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                job.getRecruiterId(),
                job.getJobTitle(),
                job.getCompanyName(),
                job.getLocation(),
                job.getJobType(),
                job.getSalary(),
                job.getDescription(),
                job.getRequirements());
    }

    // View all jobs
    public List<Job> findAll() {

        String sql = "SELECT * FROM jobs ORDER BY posted_at DESC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Job job = new Job();

            job.setJobId(rs.getInt("job_id"));
            job.setRecruiterId(rs.getInt("recruiter_id"));
            job.setJobTitle(rs.getString("job_title"));
            job.setCompanyName(rs.getString("company_name"));
            job.setLocation(rs.getString("location"));
            job.setJobType(rs.getString("job_type"));
            job.setSalary(rs.getString("salary"));
            job.setDescription(rs.getString("description"));
            job.setRequirements(rs.getString("requirements"));

            return job;
        });
    }

    // View jobs by recruiter
    public List<Job> findByRecruiterId(int recruiterId) {

        String sql = """
                SELECT * FROM jobs
                WHERE recruiter_id = ?
                ORDER BY posted_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Job job = new Job();

            job.setJobId(rs.getInt("job_id"));
            job.setRecruiterId(rs.getInt("recruiter_id"));
            job.setJobTitle(rs.getString("job_title"));
            job.setCompanyName(rs.getString("company_name"));
            job.setLocation(rs.getString("location"));
            job.setJobType(rs.getString("job_type"));
            job.setSalary(rs.getString("salary"));
            job.setDescription(rs.getString("description"));
            job.setRequirements(rs.getString("requirements"));

            return job;
        }, recruiterId);
    }

    // Find job by ID
    public Job findById(int jobId) {

        String sql = "SELECT * FROM jobs WHERE job_id = ?";

        List<Job> jobs = jdbcTemplate.query(sql, (rs, rowNum) -> {

            Job job = new Job();

            job.setJobId(rs.getInt("job_id"));
            job.setRecruiterId(rs.getInt("recruiter_id"));
            job.setJobTitle(rs.getString("job_title"));
            job.setCompanyName(rs.getString("company_name"));
            job.setLocation(rs.getString("location"));
            job.setJobType(rs.getString("job_type"));
            job.setSalary(rs.getString("salary"));
            job.setDescription(rs.getString("description"));
            job.setRequirements(rs.getString("requirements"));

            return job;
        }, jobId);

        return jobs.isEmpty() ? null : jobs.get(0);
    }

    // Update job
    public int update(Job job) {

        String sql = """
                UPDATE jobs
                SET job_title = ?, company_name = ?,
                    location = ?, job_type = ?, salary = ?,
                    description = ?, requirements = ?
                WHERE job_id = ? AND recruiter_id = ?
                """;

        return jdbcTemplate.update(
                sql,
                job.getJobTitle(),
                job.getCompanyName(),
                job.getLocation(),
                job.getJobType(),
                job.getSalary(),
                job.getDescription(),
                job.getRequirements(),
                job.getJobId(),
                job.getRecruiterId());
    }

    // Delete job
    public int delete(int jobId, int recruiterId) {

        String sql = """
                DELETE FROM jobs
                WHERE job_id = ? AND recruiter_id = ?
                """;

        return jdbcTemplate.update(sql, jobId, recruiterId);
    }

    // Search and filter jobs
    public List<Job> searchJobs(
            String keyword,
            String location,
            String jobType) {

        String sql = """
                SELECT * FROM jobs
                WHERE (? = '' OR job_title LIKE ?
                       OR company_name LIKE ?
                       OR description LIKE ?)
                AND (? = '' OR location LIKE ?)
                AND (? = '' OR job_type = ?)
                ORDER BY posted_at DESC
                """;

        String searchKeyword = "%" + keyword + "%";
        String searchLocation = "%" + location + "%";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Job job = new Job();

            job.setJobId(rs.getInt("job_id"));
            job.setRecruiterId(rs.getInt("recruiter_id"));
            job.setJobTitle(rs.getString("job_title"));
            job.setCompanyName(rs.getString("company_name"));
            job.setLocation(rs.getString("location"));
            job.setJobType(rs.getString("job_type"));
            job.setSalary(rs.getString("salary"));
            job.setDescription(rs.getString("description"));
            job.setRequirements(rs.getString("requirements"));

            return job;

        },
                keyword, searchKeyword, searchKeyword, searchKeyword,
                location, searchLocation,
                jobType, jobType);
    }

}
