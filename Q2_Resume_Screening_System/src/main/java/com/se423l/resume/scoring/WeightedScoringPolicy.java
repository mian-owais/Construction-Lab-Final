package com.se423l.resume.scoring;

import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ParsedResume;
import com.se423l.resume.model.ScreeningStatus;
import java.util.List;
import java.util.Locale;

/**
 * Reusable scoring policy eliminating duplicated skill loops and magic numbers.
 */
public class WeightedScoringPolicy implements ScoringPolicy {
    public static final double SKILL_WEIGHT = 0.50;
    public static final double EXPERIENCE_WEIGHT = 0.20;
    public static final double AI_WEIGHT = 0.30;

    public static final double POINTS_PER_YEAR = 10.0;
    public static final double SHORTLIST_THRESHOLD = 70.0;
    public static final double REVIEW_THRESHOLD = 50.0;
    public static final double MAX_SCORE = 100.0;

    @Override
    public double calculateSkillScore(ParsedResume parsedResume, List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return 0.0;
        }
        long matched = requiredSkills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .map(skill -> skill.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .filter(parsedResume.getDetectedSkills()::contains)
                .count();
        long uniqueRequired = requiredSkills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .map(skill -> skill.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .count();
        return uniqueRequired == 0 ? 0.0 : clamp(((double) matched / uniqueRequired) * MAX_SCORE);
    }

    @Override
    public double calculateExperienceScore(CandidateInfo candidate) {
        return clamp(candidate.getYearsOfExperience() * POINTS_PER_YEAR);
    }

    @Override
    public double calculateTotalScore(double skillScore, double experienceScore, double aiScore) {
        double raw = (skillScore * SKILL_WEIGHT)
                + (experienceScore * EXPERIENCE_WEIGHT)
                + (aiScore * AI_WEIGHT);
        return Math.round(clamp(raw) * 100.0) / 100.0;
    }

    @Override
    public ScreeningStatus classify(double totalScore, boolean usedAiFallback) {
        if (usedAiFallback) {
            return ScreeningStatus.MANUAL_REVIEW_FALLBACK;
        }
        if (totalScore >= SHORTLIST_THRESHOLD) {
            return ScreeningStatus.SHORTLISTED;
        }
        if (totalScore >= REVIEW_THRESHOLD) {
            return ScreeningStatus.UNDER_REVIEW;
        }
        return ScreeningStatus.REJECTED;
    }

    private double clamp(double value) {
        return Math.max(0.0, Math.min(MAX_SCORE, value));
    }
}
