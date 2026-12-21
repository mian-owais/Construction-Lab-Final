package com.se423l.event.model;

import java.util.Objects;

/**
 * Immutable participant value object.
 */
public final class Participant {
    private final String participantId;
    private final String fullName;
    private final String email;

    public Participant(String participantId, String fullName, String email) {
        if (participantId == null || participantId.isBlank()) {
            throw new IllegalArgumentException("participantId must not be null or blank.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("fullName must not be null or blank.");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Valid email is required for participant: " + participantId);
        }
        this.participantId = participantId.trim();
        this.fullName = fullName.trim();
        this.email = email.trim();
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Participant other)) {
            return false;
        }
        return participantId.equals(other.participantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(participantId);
    }
}
