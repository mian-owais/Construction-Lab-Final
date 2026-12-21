package com.se423l.event.session;

import com.se423l.event.model.ConferenceSession;
import com.se423l.event.model.RegistrationStatus;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Session management module enforcing per-session capacity limits and duplicate
 * registration prevention atomically using a per-session {@link ReentrantLock}.
 *
 * <p>Using one lock per session keeps unrelated sessions completely non-blocking
 * relative to one another while preventing check-then-act race conditions inside
 * any single session.</p>
 */
public class SessionManager {
    private final Map<String, SessionSlot> sessions = new ConcurrentHashMap<>();

    public void addSession(ConferenceSession session) {
        if (session == null) {
            throw new IllegalArgumentException("session must not be null.");
        }
        SessionSlot previous = sessions.putIfAbsent(session.getSessionId(), new SessionSlot(session));
        if (previous != null) {
            throw new IllegalArgumentException("Session already exists: " + session.getSessionId());
        }
    }

    public RegistrationStatus tryReserveSeat(String sessionId, String participantId) {
        SessionSlot slot = sessions.get(sessionId);
        if (slot == null) {
            return RegistrationStatus.SESSION_NOT_FOUND;
        }
        return slot.tryReserve(participantId);
    }

    public Optional<ConferenceSession> findSession(String sessionId) {
        SessionSlot slot = sessions.get(sessionId);
        return slot == null ? Optional.empty() : Optional.of(slot.session);
    }

    public int getRegisteredCount(String sessionId) {
        SessionSlot slot = sessions.get(sessionId);
        return slot == null ? 0 : slot.getRegisteredCount();
    }

    public int getRemainingSeats(String sessionId) {
        SessionSlot slot = sessions.get(sessionId);
        return slot == null ? 0 : slot.getRemainingSeats();
    }

    public Collection<ConferenceSession> getAllSessions() {
        return Collections.unmodifiableCollection(
                sessions.values().stream().map(slot -> slot.session).toList());
    }

    private static final class SessionSlot {
        private final ConferenceSession session;
        private final ReentrantLock lock = new ReentrantLock();
        private final Set<String> enrolledParticipants = new HashSet<>();

        SessionSlot(ConferenceSession session) {
            this.session = session;
        }

        RegistrationStatus tryReserve(String participantId) {
            lock.lock();
            try {
                if (enrolledParticipants.contains(participantId)) {
                    return RegistrationStatus.DUPLICATE_REJECTED;
                }
                if (enrolledParticipants.size() >= session.getCapacity()) {
                    return RegistrationStatus.SESSION_FULL;
                }
                enrolledParticipants.add(participantId);
                return RegistrationStatus.CONFIRMED;
            } finally {
                lock.unlock();
            }
        }

        int getRegisteredCount() {
            lock.lock();
            try {
                return enrolledParticipants.size();
            } finally {
                lock.unlock();
            }
        }

        int getRemainingSeats() {
            lock.lock();
            try {
                return session.getCapacity() - enrolledParticipants.size();
            } finally {
                lock.unlock();
            }
        }
    }
}
