package com.se423l.resume.audit;

import com.se423l.resume.model.AuditAction;
import com.se423l.resume.model.AuditEvent;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Thread-safe in-memory audit trail returning immutable event snapshots.
 */
public class InMemoryAuditTrail implements AuditLogger {
    private final List<AuditEvent> events = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void record(String candidateId, AuditAction action, String status, String detail) {
        String safeCandidateId = (candidateId == null || candidateId.isBlank()) ? "UNKNOWN" : candidateId;
        events.add(new AuditEvent(Instant.now(), safeCandidateId, action, status, detail));
    }

    @Override
    public List<AuditEvent> getEvents() {
        synchronized (events) {
            return Collections.unmodifiableList(new ArrayList<>(events));
        }
    }
}
