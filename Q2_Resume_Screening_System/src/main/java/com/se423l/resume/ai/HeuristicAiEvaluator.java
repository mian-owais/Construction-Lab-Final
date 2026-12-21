package com.se423l.resume.ai;

import com.se423l.resume.exception.AiEvaluationException;
import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ParsedResume;

/**
 * Deterministic local AI evaluator used for repeatable demos and offline builds.
 * Simulates an outage when resume text contains {@code SIMULATE_AI_FAILURE}.
 */
public class HeuristicAiEvaluator implements AiEvaluator {

    @Override
    public AiEvaluationResult evaluate(CandidateInfo candidate, ParsedResume parsedResume) {
        if (parsedResume.getNormalizedText().contains("simulate_ai_failure")) {
            throw new AiEvaluationException("Simulated AI evaluation service outage.");
        }
        double score = 50.0;
        score += Math.min(parsedResume.getDetectedSkills().size() * 10.0, 30.0);
        if (parsedResume.getNormalizedText().length() > 120) {
            score += 10.0;
        }
        if (candidate.getYearsOfExperience() >= 3) {
            score += 10.0;
        }
        score = Math.min(score, 100.0);
        return new AiEvaluationResult(score, "Heuristic AI evaluation completed", false);
    }
}
