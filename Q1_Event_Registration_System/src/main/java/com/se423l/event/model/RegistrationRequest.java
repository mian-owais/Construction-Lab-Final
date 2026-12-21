package com.se423l.event.model;

import java.util.Objects;

/**
 * Immutable request submitted by a participant to join a specific conference session.
 */
public final class RegistrationRequest {
    private final String requestId;
    private final Participant participant;
    private final String sessionId;

    public RegistrationRequest(String requestId, Participant participant, String sessionId) {
        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException("requestId must not be null or blank.");
        }
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("sessionId must not be null or blank.");
        }
        this.requestId = requestId.trim();
        this.participant = Objects.requireNonNull(participant, "participant must not be null.");
        this.sessionId = sessionId.trim();
    }

    public String getRequestId() {
        return requestId;
    }

    public Participant getParticipant() {
        return participant;
    }

    public String getSessionId() {
        return sessionId;
    }
}
