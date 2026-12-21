package com.se423l.medical.model;

import java.util.Objects;

/**
 * Immutable value object representing a single structured finding extracted
 * from a medical report during analysis.
 */
public final class AnalysisFinding {
    private final String label;
    private final String detail;
    private final SeverityLevel severity;

    public AnalysisFinding(String label, String detail, SeverityLevel severity) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Finding label must not be null or blank.");
        }
        if (detail == null || detail.isBlank()) {
            throw new IllegalArgumentException("Finding detail must not be null or blank.");
        }
        this.label = label.trim();
        this.detail = detail.trim();
        this.severity = Objects.requireNonNull(severity, "Severity must not be null.");
    }

    public String getLabel() {
        return label;
    }

    public String getDetail() {
        return detail;
    }

    public SeverityLevel getSeverity() {
        return severity;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s", severity, label, detail);
    }
}
