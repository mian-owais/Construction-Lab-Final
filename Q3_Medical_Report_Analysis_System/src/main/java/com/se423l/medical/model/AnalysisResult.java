package com.se423l.medical.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable analysis output produced by a {@link com.se423l.medical.analysis.MedicalReportProcessor}.
 * Captures worker-thread metadata and timestamps to make concurrent execution auditable.
 */
public final class AnalysisResult {
    private final String reportId;
    private final String patientId;
    private final String sourceFileName;
    private final ReportCategory category;
    private final SeverityLevel overallSeverity;
    private final String summary;
    private final List<AnalysisFinding> findings;
    private final String processedByThread;
    private final Instant processedAt;
    private final long durationMillis;

    public AnalysisResult(
            String reportId,
            String patientId,
            String sourceFileName,
            ReportCategory category,
            SeverityLevel overallSeverity,
            String summary,
            List<AnalysisFinding> findings,
            String processedByThread,
            Instant processedAt,
            long durationMillis) {
        this.reportId = Objects.requireNonNull(reportId, "reportId must not be null.");
        this.patientId = Objects.requireNonNull(patientId, "patientId must not be null.");
        this.sourceFileName = Objects.requireNonNull(sourceFileName, "sourceFileName must not be null.");
        this.category = Objects.requireNonNull(category, "category must not be null.");
        this.overallSeverity = Objects.requireNonNull(overallSeverity, "overallSeverity must not be null.");
        this.summary = Objects.requireNonNull(summary, "summary must not be null.");
        // Defensive copy keeps result thread-safe when shared across consumers.
        this.findings = Collections.unmodifiableList(
                new ArrayList<>(Objects.requireNonNull(findings, "findings must not be null.")));
        this.processedByThread = Objects.requireNonNull(processedByThread, "processedByThread must not be null.");
        this.processedAt = Objects.requireNonNull(processedAt, "processedAt must not be null.");
        this.durationMillis = Math.max(0L, durationMillis);
    }

    public String getReportId() {
        return reportId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getSourceFileName() {
        return sourceFileName;
    }

    public ReportCategory getCategory() {
        return category;
    }

    public SeverityLevel getOverallSeverity() {
        return overallSeverity;
    }

    public String getSummary() {
        return summary;
    }

    public List<AnalysisFinding> getFindings() {
        return findings;
    }

    public String getProcessedByThread() {
        return processedByThread;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public long getDurationMillis() {
        return durationMillis;
    }
}
