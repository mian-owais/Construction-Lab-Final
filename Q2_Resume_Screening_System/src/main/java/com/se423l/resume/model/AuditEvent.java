package com.se423l.resume.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable audit trail record capturing who was screened, when, what happened, and its outcome.
 */
public final class AuditEvent {
    private final Instant timestamp;
    private final String candidateId;
    private final AuditAction action;
    private final String status;
    private final String detail;

    public AuditEvent(Instant timestamp, String candidateId, AuditAction action, String status, String detail) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp must not be null.");
        this.candidateId = Objects.requireNonNull(candidateId, "candidateId must not be null.");
        this.action = Objects.requireNonNull(action, "action must not be null.");
        this.status = Objects.requireNonNull(status, "status must not be null.");
        this.detail = Objects.requireNonNull(detail, "detail must not be null.");
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getCandidateId() {
        return candidateId;
    }

    public AuditAction getAction() {
        return action;
    }

    public String getStatus() {
        return status;
    }

    public String getDetail() {
        return detail;
    }

    @Override
    public String toString() {
        return String.format("[%s] candidate=%s action=%s status=%s detail=%s",
                timestamp, candidateId, action, status, detail);
    }
}
