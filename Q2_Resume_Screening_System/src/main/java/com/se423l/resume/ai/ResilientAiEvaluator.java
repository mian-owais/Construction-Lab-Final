package com.se423l.resume.ai;

import com.se423l.resume.audit.AuditLogger;
import com.se423l.resume.exception.AiEvaluationException;
import com.se423l.resume.model.AuditAction;
import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ParsedResume;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Fail-safe decorator around {@link AiEvaluator}.
 * Retries transient AI failures up to {@code maxRetries}; if all attempts fail,
 * returns a neutral fallback result marked for manual review instead of crashing
 * or silently swallowing exceptions.
 */
public class ResilientAiEvaluator implements AiEvaluator {
    public static final double FALLBACK_SCORE = 50.0;
    private static final Logger LOGGER = Logger.getLogger(ResilientAiEvaluator.class.getName());

    private final AiEvaluator delegate;
    private final AuditLogger auditLogger;
    private final int maxRetries;

    public ResilientAiEvaluator(AiEvaluator delegate, AuditLogger auditLogger, int maxRetries) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null.");
        this.auditLogger = Objects.requireNonNull(auditLogger, "auditLogger must not be null.");
        if (maxRetries < 0) {
            throw new IllegalArgumentException("maxRetries must be >= 0.");
        }
        this.maxRetries = maxRetries;
    }

    @Override
    public AiEvaluationResult evaluate(CandidateInfo candidate, ParsedResume parsedResume) {
        int maxAttempts = maxRetries + 1;
        AiEvaluationException lastFailure = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return delegate.evaluate(candidate, parsedResume);
            } catch (AiEvaluationException ex) {
                lastFailure = ex;
                LOGGER.log(Level.WARNING, "AI evaluation attempt {0}/{1} failed for candidate {2}: {3}",
                        new Object[]{attempt, maxAttempts, candidate.getCandidateId(), ex.getMessage()});
                if (attempt < maxAttempts) {
                    auditLogger.record(
                            candidate.getCandidateId(),
                            AuditAction.AI_RETRY,
                            "RETRYING",
                            "Attempt " + attempt + " failed: " + ex.getMessage());
                }
            }
        }

        String reason = lastFailure == null ? "Unknown AI failure" : lastFailure.getMessage();
        LOGGER.log(Level.WARNING, "AI evaluation exhausted retries for candidate {0}; activating fail-safe fallback.",
                candidate.getCandidateId());
        auditLogger.record(
                candidate.getCandidateId(),
                AuditAction.AI_FALLBACK_TRIGGERED,
                "MANUAL_REVIEW_FALLBACK",
                "Fallback score applied after " + maxAttempts + " attempt(s): " + reason);
        return new AiEvaluationResult(FALLBACK_SCORE, "AI unavailable — routed for manual review: " + reason, true);
    }
}
