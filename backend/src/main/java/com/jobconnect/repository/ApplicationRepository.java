
package com.jobconnect.repository;

import com.jobconnect.model.Application;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ApplicationRepository {

    private final JdbcTemplate jdbcTemplate;

    public ApplicationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void apply(Application application) {

        String sql = """
                INSERT INTO applications
                (job_id, candidate_id, resume_path)
                VALUES (?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                application.getJobId(),
                application.getCandidateId(),
                application.getResumePath());
    }

    public List<Application> findByCandidateId(int candidateId) {

        String sql = """
                SELECT
                    a.application_id,
                    a.job_id,
                    a.candidate_id,
                    a.resume_path,
                    a.status,
                    a.applied_at,
                    j.job_title,
                    j.company_name
                FROM applications a
                JOIN jobs j ON a.job_id = j.job_id
                WHERE a.candidate_id = ?
                ORDER BY a.applied_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Application application = new Application(
                    rs.getInt("application_id"),
                    rs.getInt("job_id"),
                    rs.getInt("candidate_id"),
                    rs.getString("resume_path"),
                    rs.getString("status"),
                    rs.getTimestamp("applied_at"));

            application.setJobTitle(rs.getString("job_title"));
            application.setCompanyName(rs.getString("company_name"));

            return application;
        }, candidateId);
    }

    public List<Application> findByJobId(int jobId) {

        String sql = """
                SELECT
                    a.application_id,
                    a.job_id,
                    a.candidate_id,
                    a.resume_path,
                    a.status,
                    a.applied_at,
                    c.full_name,
                    c.email,
                    c.skills
                FROM applications a
                JOIN candidates c
                    ON a.candidate_id = c.candidate_id
                WHERE a.job_id = ?
                ORDER BY a.applied_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Application application = new Application(
                    rs.getInt("application_id"),
                    rs.getInt("job_id"),
                    rs.getInt("candidate_id"),
                    rs.getString("resume_path"),
                    rs.getString("status"),
                    rs.getTimestamp("applied_at"));

            application.setCandidateName(rs.getString("full_name"));
            application.setEmail(rs.getString("email"));
            application.setSkills(rs.getString("skills"));

            return application;
        }, jobId);
    }

    public int updateStatus(int applicationId, String status) {

        String sql = """
                UPDATE applications
                SET status = ?
                WHERE application_id = ?
                """;

        return jdbcTemplate.update(sql, status, applicationId);
    }
}
