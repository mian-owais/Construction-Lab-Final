package com.se423l.event.record;

import com.se423l.event.model.RegistrationRecord;
import com.se423l.event.model.RegistrationStatus;
import java.util.List;
import java.util.Map;

/**
 * Storage abstraction for conference registration records.
 */
public interface RegistrationRecordRepository {
    void save(RegistrationRecord record);

    List<RegistrationRecord> findAll();

    List<RegistrationRecord> findBySessionId(String sessionId);

    Map<RegistrationStatus, Long> countByStatus();
}
