package com.se423l.resume.ai;

import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ParsedResume;

/**
 * Abstraction for AI-based candidate resume evaluation.
 * Allows plugging in remote clients, resilient wrappers, stubs, and mocks.
 */
public interface AiEvaluator {
    AiEvaluationResult evaluate(CandidateInfo candidate, ParsedResume parsedResume);
}
