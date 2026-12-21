package com.se423l.resume.model;

/**
 * Immutable candidate profile passed into the screening pipeline.
 */
public final class CandidateInfo {
    private final String candidateId;
    private final String fullName;
    private final String email;
    private final int yearsOfExperience;

    public CandidateInfo(String candidateId, String fullName, String email, int yearsOfExperience) {
        this.candidateId = candidateId;
        this.fullName = fullName;
        this.email = email;
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getCandidateId() {
        return candidateId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }
}
