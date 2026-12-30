package com.jobconnect.repository;

import com.jobconnect.model.Candidate;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CandidateRepository {

    private final JdbcTemplate jdbcTemplate;

    public CandidateRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByEmail(String email) {

        String sql = "SELECT COUNT(*) FROM candidates WHERE email = ?";

        Integer count = jdbcTemplate.queryForObject(
            sql, Integer.class, email
        );

        return count != null && count > 0;
    }

    public void save(Candidate candidate) {

        String sql = """
            INSERT INTO candidates
            (full_name, email, password, phone, skills)
            VALUES (?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
            sql,
            candidate.getFullName(),
            candidate.getEmail(),
            candidate.getPassword(),
            candidate.getPhone(),
            candidate.getSkills()
        );
    }

    public String findPasswordByEmail(String email) {

    String sql = "SELECT password FROM candidates WHERE email = ?";

    return jdbcTemplate.query(
        sql,
        rs -> rs.next() ? rs.getString("password") : null,
        email
    );
}

public Integer findIdByEmail(String email) {
    return jdbcTemplate.query(
        "SELECT candidate_id FROM candidates WHERE email = ?",
        rs -> rs.next() ? rs.getInt("candidate_id") : null,
        email
    );
}

}