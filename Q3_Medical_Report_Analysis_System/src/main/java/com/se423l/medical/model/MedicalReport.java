package com.se423l.medical.model;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Encapsulated, immutable representation of an uploaded and parsed medical report.
 * Exposes read-only views of extracted key-value fields to protect internal state.
 */
public final class MedicalReport {
    private final String reportId;
    private final String patientId;
    private final String sourceFileName;
    private final ReportFormat format;
    private final ReportCategory declaredCategory;
    private final String rawContent;
    private final Map<String, String> extractedFields;
    private final Instant uploadedAt;

    public MedicalReport(
            String reportId,
            String patientId,
            String sourceFileName,
            ReportFormat format,
            ReportCategory declaredCategory,
            String rawContent,
            Map<String, String> extractedFields,
            Instant uploadedAt) {
        if (reportId == null || reportId.isBlank()) {
            throw new IllegalArgumentException("reportId must not be null or blank.");
        }
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("patientId must not be null or blank.");
        }
        if (sourceFileName == null || sourceFileName.isBlank()) {
            throw new IllegalArgumentException("sourceFileName must not be null or blank.");
        }
        if (rawContent == null || rawContent.isBlank()) {
            throw new IllegalArgumentException("rawContent must not be null or blank.");
        }
        this.reportId = reportId.trim();
        this.patientId = patientId.trim();
        this.sourceFileName = sourceFileName.trim();
        this.format = Objects.requireNonNull(format, "format must not be null.");
        this.declaredCategory = Objects.requireNonNull(declaredCategory, "declaredCategory must not be null.");
        this.rawContent = rawContent;
        // Defensive copy prevents callers from mutating internal state after construction.
        this.extractedFields = Collections.unmodifiableMap(
                new LinkedHashMap<>(Objects.requireNonNull(extractedFields, "extractedFields must not be null.")));
        this.uploadedAt = Objects.requireNonNull(uploadedAt, "uploadedAt must not be null.");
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

    public ReportFormat getFormat() {
        return format;
    }

    public ReportCategory getDeclaredCategory() {
        return declaredCategory;
    }

    public String getRawContent() {
        return rawContent;
    }

    public Map<String, String> getExtractedFields() {
        return extractedFields;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }
}
