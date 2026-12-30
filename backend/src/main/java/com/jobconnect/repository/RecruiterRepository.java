package com.jobconnect.repository;

import com.jobconnect.model.Recruiter;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RecruiterRepository {

    private final JdbcTemplate jdbcTemplate;

    public RecruiterRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByEmail(String email) {

        String sql = "SELECT COUNT(*) FROM recruiters WHERE email = ?";

        Integer count = jdbcTemplate.queryForObject(
            sql, Integer.class, email
        );

        return count != null && count > 0;
    }

    public void save(Recruiter recruiter) {

        String sql = """
            INSERT INTO recruiters
            (company_name, recruiter_name, email, password, phone)
            VALUES (?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
            sql,
            recruiter.getCompanyName(),
            recruiter.getRecruiterName(),
            recruiter.getEmail(),
            recruiter.getPassword(),
            recruiter.getPhone()
        );
    }

    public String findPasswordByEmail(String email) {

    String sql = "SELECT password FROM recruiters WHERE email = ?";

    return jdbcTemplate.query(
        sql,
        rs -> rs.next() ? rs.getString("password") : null,
        email
    );
}

public Integer findIdByEmail(String email) {
    return jdbcTemplate.query(
        "SELECT recruiter_id FROM recruiters WHERE email = ?",
        rs -> rs.next() ? rs.getInt("recruiter_id") : null,
        email
    );
}
}