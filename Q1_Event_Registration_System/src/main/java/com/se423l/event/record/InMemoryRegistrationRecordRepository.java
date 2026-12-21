package com.se423l.event.record;

import com.se423l.event.model.RegistrationRecord;
import com.se423l.event.model.RegistrationStatus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Thread-safe in-memory registration record repository returning immutable snapshots.
 */
public class InMemoryRegistrationRecordRepository implements RegistrationRecordRepository {
    private final List<RegistrationRecord> records = new CopyOnWriteArrayList<>();

    @Override
    public void save(RegistrationRecord record) {
        records.add(Objects.requireNonNull(record, "record must not be null."));
    }

    @Override
    public List<RegistrationRecord> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(records));
    }

    @Override
    public List<RegistrationRecord> findBySessionId(String sessionId) {
        return records.stream()
                .filter(record -> record.getSessionId().equals(sessionId))
                .toList();
    }

    @Override
    public Map<RegistrationStatus, Long> countByStatus() {
        return records.stream()
                .collect(Collectors.groupingBy(RegistrationRecord::getStatus, Collectors.counting()));
    }
}
