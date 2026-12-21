package com.se423l.resume.audit;

import com.se423l.resume.model.AuditAction;
import com.se423l.resume.model.AuditEvent;
import java.util.List;

/**
 * Contract for recording and retrieving structured screening audit events.
 */
public interface AuditLogger {
    void record(String candidateId, AuditAction action, String status, String detail);

    List<AuditEvent> getEvents();
}
