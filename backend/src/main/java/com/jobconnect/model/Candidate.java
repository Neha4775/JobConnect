package com.jobconnect.model;

public class Candidate {

    private int candidateId;
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private String skills;

    public Candidate() {
    }

    public Candidate(String fullName, String email,
                     String password, String phone,
                     String skills) {

        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.skills = skills;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }
}