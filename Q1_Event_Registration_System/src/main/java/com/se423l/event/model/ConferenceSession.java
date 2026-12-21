package com.se423l.event.model;

/**
 * Immutable metadata describing a conference session and its maximum capacity.
 */
public final class ConferenceSession {
    private final String sessionId;
    private final String title;
    private final int capacity;

    public ConferenceSession(String sessionId, String title, int capacity) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("sessionId must not be null or blank.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be null or blank.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Session capacity must be > 0.");
        }
        this.sessionId = sessionId.trim();
        this.title = title.trim();
        this.capacity = capacity;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getTitle() {
        return title;
    }

    public int getCapacity() {
        return capacity;
    }
}
