package com.se423l.resume.model;

/**
 * Audit trail event categories for traceability across screening stages.
 */
public enum AuditAction {
    VALIDATION_FAILED,
    RESUME_PARSED,
    AI_RETRY,
    AI_FALLBACK_TRIGGERED,
    SCREENING_COMPLETED
}
