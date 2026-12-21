package com.se423l.resume.ai;

import java.util.Objects;

/**
 * Immutable output from an AI resume evaluator.
 */
public final class AiEvaluationResult {
    private final double score;
    private final String summary;
    private final boolean fallback;

    public AiEvaluationResult(double score, String summary, boolean fallback) {
        this.score = score;
        this.summary = Objects.requireNonNull(summary, "summary must not be null.");
        this.fallback = fallback;
    }

    public double getScore() {
        return score;
    }

    public String getSummary() {
        return summary;
    }

    public boolean isFallback() {
        return fallback;
    }
}
