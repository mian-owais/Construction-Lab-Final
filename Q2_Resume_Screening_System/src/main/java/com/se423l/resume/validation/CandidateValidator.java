package com.se423l.resume.validation;

import com.se423l.resume.exception.InvalidCandidateException;
import com.se423l.resume.model.CandidateInfo;
import java.util.regex.Pattern;

/**
 * Fail-fast guard-clause validator for {@link CandidateInfo}.
 */
public class CandidateValidator {
    public static final int MIN_EXPERIENCE_YEARS = 0;
    public static final int MAX_EXPERIENCE_YEARS = 40;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public void validate(CandidateInfo candidate) {
        if (candidate == null) {
            throw new InvalidCandidateException("Candidate information must not be null.");
        }
        if (candidate.getCandidateId() == null || candidate.getCandidateId().isBlank()) {
            throw new InvalidCandidateException("Candidate ID must not be null or blank.");
        }
        if (candidate.getFullName() == null || candidate.getFullName().isBlank()) {
            throw new InvalidCandidateException("Candidate full name must not be null or blank.");
        }
        if (candidate.getEmail() == null || !EMAIL_PATTERN.matcher(candidate.getEmail().trim()).matches()) {
            throw new InvalidCandidateException("Invalid candidate email: " + candidate.getEmail());
        }
        int years = candidate.getYearsOfExperience();
        if (years < MIN_EXPERIENCE_YEARS || years > MAX_EXPERIENCE_YEARS) {
            throw new InvalidCandidateException(String.format(
                    "Years of experience must be between %d and %d (received %d).",
                    MIN_EXPERIENCE_YEARS, MAX_EXPERIENCE_YEARS, years));
        }
    }
}
