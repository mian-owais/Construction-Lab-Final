package com.se423l.event.registration;

import com.se423l.event.model.RegistrationRecord;
import com.se423l.event.model.RegistrationRequest;
import com.se423l.event.model.RegistrationStatus;
import com.se423l.event.record.RegistrationRecordRepository;
import com.se423l.event.session.SessionManager;
import java.time.Instant;
import java.util.Objects;

/**
 * Participant registration module coordinating seat reservation through
 * {@link SessionManager} and persisting audit records into {@link RegistrationRecordRepository}.
 */
public class RegistrationService {
    private final SessionManager sessionManager;
    private final RegistrationRecordRepository recordRepository;

    public RegistrationService(SessionManager sessionManager, RegistrationRecordRepository recordRepository) {
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager must not be null.");
        this.recordRepository = Objects.requireNonNull(recordRepository, "recordRepository must not be null.");
    }

    public RegistrationRecord register(RegistrationRequest request) {
        Objects.requireNonNull(request, "request must not be null.");
        RegistrationStatus status = sessionManager.tryReserveSeat(
                request.getSessionId(), request.getParticipant().getParticipantId());

        RegistrationRecord record = new RegistrationRecord(
                request.getRequestId(),
                request.getParticipant().getParticipantId(),
                request.getSessionId(),
                status,
                describeOutcome(status, request.getSessionId()),
                Thread.currentThread().getName(),
                Instant.now());
        recordRepository.save(record);
        return record;
    }

    private String describeOutcome(RegistrationStatus status, String sessionId) {
        return switch (status) {
            case CONFIRMED -> "Seat reserved in session " + sessionId;
            case DUPLICATE_REJECTED -> "Participant already registered for session " + sessionId;
            case SESSION_FULL -> "Session " + sessionId + " has reached maximum capacity";
            case SESSION_NOT_FOUND -> "Session " + sessionId + " does not exist";
            case FAILED -> "Registration processing failed for session " + sessionId;
        };
    }
}
