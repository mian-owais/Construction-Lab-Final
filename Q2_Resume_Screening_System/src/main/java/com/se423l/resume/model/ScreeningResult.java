package com.se423l.resume.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable screening result replacing raw untyped {@code Map<String, Object>} rows.
 */
public final class ScreeningResult {
    private final String candidateId;
    private final String candidateName;
    private final double skillScore;
    private final double experienceScore;
    private final double aiScore;
    private final double totalScore;
    private final ScreeningStatus status;
    private final boolean usedAiFallback;
    private final String rationale;
    private final Instant evaluatedAt;

    public ScreeningResult(
            String candidateId,
            String candidateName,
            double skillScore,
            double experienceScore,
            double aiScore,
            double totalScore,
            ScreeningStatus status,
            boolean usedAiFallback,
            String rationale,
            Instant evaluatedAt) {
        this.candidateId = Objects.requireNonNull(candidateId, "candidateId must not be null.");
        this.candidateName = Objects.requireNonNull(candidateName, "candidateName must not be null.");
        this.skillScore = skillScore;
        this.experienceScore = experienceScore;
        this.aiScore = aiScore;
        this.totalScore = totalScore;
        this.status = Objects.requireNonNull(status, "status must not be null.");
        this.usedAiFallback = usedAiFallback;
        this.rationale = Objects.requireNonNull(rationale, "rationale must not be null.");
        this.evaluatedAt = Objects.requireNonNull(evaluatedAt, "evaluatedAt must not be null.");
    }

    public String getCandidateId() {
        return candidateId;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public double getSkillScore() {
        return skillScore;
    }

    public double getExperienceScore() {
        return experienceScore;
    }

    public double getAiScore() {
        return aiScore;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public ScreeningStatus getStatus() {
        return status;
    }

    public boolean isUsedAiFallback() {
        return usedAiFallback;
    }

    public String getRationale() {
        return rationale;
    }

    public Instant getEvaluatedAt() {
        return evaluatedAt;
    }
}
