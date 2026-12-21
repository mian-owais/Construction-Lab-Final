package com.se423l.event.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable audit record produced for every processed registration request.
 */
public final class RegistrationRecord {
    private final String requestId;
    private final String participantId;
    private final String sessionId;
    private final RegistrationStatus status;
    private final String message;
    private final String processedByThread;
    private final Instant recordedAt;

    public RegistrationRecord(
            String requestId,
            String participantId,
            String sessionId,
            RegistrationStatus status,
            String message,
            String processedByThread,
            Instant recordedAt) {
        this.requestId = Objects.requireNonNull(requestId, "requestId must not be null.");
        this.participantId = Objects.requireNonNull(participantId, "participantId must not be null.");
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null.");
        this.status = Objects.requireNonNull(status, "status must not be null.");
        this.message = Objects.requireNonNull(message, "message must not be null.");
        this.processedByThread = Objects.requireNonNull(processedByThread, "processedByThread must not be null.");
        this.recordedAt = Objects.requireNonNull(recordedAt, "recordedAt must not be null.");
    }

    public String getRequestId() {
        return requestId;
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getProcessedByThread() {
        return processedByThread;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
