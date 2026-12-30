package com.jobconnect.model;

public class Recruiter {

    private int recruiterId;
    private String companyName;
    private String recruiterName;
    private String email;
    private String password;
    private String phone;

    public Recruiter() {
    }

    public Recruiter(String companyName, String recruiterName,
                     String email, String password, String phone) {

        this.companyName = companyName;
        this.recruiterName = recruiterName;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }

    public int getRecruiterId() {
        return recruiterId;
    }

    public void setRecruiterId(int recruiterId) {
        this.recruiterId = recruiterId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getRecruiterName() {
        return recruiterName;
    }

    public void setRecruiterName(String recruiterName) {
        this.recruiterName = recruiterName;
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
}