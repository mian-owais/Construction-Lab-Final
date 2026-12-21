package com.se423l.resume.scoring;

import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ParsedResume;
import com.se423l.resume.model.ScreeningStatus;
import java.util.List;

/**
 * Strategy interface for candidate scoring and threshold classification.
 */
public interface ScoringPolicy {
    double calculateSkillScore(ParsedResume parsedResume, List<String> requiredSkills);

    double calculateExperienceScore(CandidateInfo candidate);

    double calculateTotalScore(double skillScore, double experienceScore, double aiScore);

    ScreeningStatus classify(double totalScore, boolean usedAiFallback);
}
