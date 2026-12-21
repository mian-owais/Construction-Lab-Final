package com.se423l.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se423l.event.model.ConferenceSession;
import com.se423l.event.model.Participant;
import com.se423l.event.model.RegistrationRecord;
import com.se423l.event.model.RegistrationRequest;
import com.se423l.event.model.RegistrationStatus;
import com.se423l.event.record.InMemoryRegistrationRecordRepository;
import com.se423l.event.registration.RegistrationService;
import com.se423l.event.session.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * JUnit 5 tests covering valid registrations, duplicate rejection, multi-session
 * registration, and strict capacity enforcement under high concurrency.
 */
class SessionManagerTest {
    private SessionManager sessionManager;
    private InMemoryRegistrationRecordRepository repository;
    private RegistrationService service;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManager();
        sessionManager.addSession(new ConferenceSession("SES-1", "Clean Code Workshop", 10));
        sessionManager.addSession(new ConferenceSession("SES-2", "CI/CD Lab", 2));
        repository = new InMemoryRegistrationRecordRepository();
        service = new RegistrationService(sessionManager, repository);
    }

    @Test
    @DisplayName("Valid single and multi-session registrations succeed and record audit entries")
    void shouldAllowValidAndMultiSessionRegistrations() {
        Participant p = new Participant("P-1", "Ayesha Khan", "ayesha@uni.edu");

        RegistrationRecord r1 = service.register(new RegistrationRequest("REQ-1", p, "SES-1"));
        RegistrationRecord r2 = service.register(new RegistrationRequest("REQ-2", p, "SES-2"));

        assertEquals(RegistrationStatus.CONFIRMED, r1.getStatus());
        assertEquals(RegistrationStatus.CONFIRMED, r2.getStatus());
        assertEquals(1, sessionManager.getRegisteredCount("SES-1"));
        assertEquals(1, sessionManager.getRegisteredCount("SES-2"));
        assertEquals(2, repository.findAll().size());
    }

    @Test
    @DisplayName("Duplicate registration for same participant and session is rejected")
    void shouldRejectDuplicateRegistration() {
        Participant p = new Participant("P-1", "Ayesha Khan", "ayesha@uni.edu");

        RegistrationRecord first = service.register(new RegistrationRequest("REQ-1", p, "SES-1"));
        RegistrationRecord second = service.register(new RegistrationRequest("REQ-2", p, "SES-1"));

        assertEquals(RegistrationStatus.CONFIRMED, first.getStatus());
        assertEquals(RegistrationStatus.DUPLICATE_REJECTED, second.getStatus());
        assertEquals(1, sessionManager.getRegisteredCount("SES-1"));
    }

    @Test
    @DisplayName("Sequential capacity limit rejects registrations once session is full")
    void shouldRejectWhenSessionIsFull() {
        Participant p1 = new Participant("P-1", "One", "one@uni.edu");
        Participant p2 = new Participant("P-2", "Two", "two@uni.edu");
        Participant p3 = new Participant("P-3", "Three", "three@uni.edu");

        assertEquals(RegistrationStatus.CONFIRMED,
                service.register(new RegistrationRequest("REQ-1", p1, "SES-2")).getStatus());
        assertEquals(RegistrationStatus.CONFIRMED,
                service.register(new RegistrationRequest("REQ-2", p2, "SES-2")).getStatus());
        assertEquals(RegistrationStatus.SESSION_FULL,
                service.register(new RegistrationRequest("REQ-3", p3, "SES-2")).getStatus());
        assertEquals(2, sessionManager.getRegisteredCount("SES-2"));
        assertEquals(0, sessionManager.getRemainingSeats("SES-2"));
    }

    @Test
    @DisplayName("Unknown session returns SESSION_NOT_FOUND")
    void shouldReturnSessionNotFoundForMissingSession() {
        Participant p = new Participant("P-1", "One", "one@uni.edu");
        RegistrationRecord record = service.register(new RegistrationRequest("REQ-X", p, "SES-999"));
        assertEquals(RegistrationStatus.SESSION_NOT_FOUND, record.getStatus());
    }

    @Test
    @DisplayName("100 concurrent threads racing for 10 seats confirm EXACTLY 10 with zero overflow")
    void shouldNeverExceedCapacityUnderHighConcurrency() throws Exception {
        int totalContenders = 100;
        int workerThreads = 16;
        int capacity = 10;
        ExecutorService executor = Executors.newFixedThreadPool(workerThreads);
        CountDownLatch readyGate = new CountDownLatch(workerThreads);
        CountDownLatch startGun = new CountDownLatch(1);
        AtomicInteger confirmed = new AtomicInteger();
        AtomicInteger full = new AtomicInteger();

        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < totalContenders; i++) {
                final int id = i;
                futures.add(executor.submit(() -> {
                    Participant p = new Participant("P-" + id, "User " + id, "user" + id + "@uni.edu");
                    RegistrationRequest req = new RegistrationRequest("REQ-" + id, p, "SES-1");
                    readyGate.countDown();
                    try {
                        startGun.await();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    RegistrationStatus status = service.register(req).getStatus();
                    if (status == RegistrationStatus.CONFIRMED) {
                        confirmed.incrementAndGet();
                    } else if (status == RegistrationStatus.SESSION_FULL) {
                        full.incrementAndGet();
                    }
                }));
            }
            readyGate.await(5, TimeUnit.SECONDS);
            startGun.countDown();
            for (Future<?> f : futures) {
                f.get(10, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }

        assertEquals(capacity, confirmed.get());
        assertEquals(totalContenders - capacity, full.get());
        assertEquals(capacity, sessionManager.getRegisteredCount("SES-1"));
        assertEquals(0, sessionManager.getRemainingSeats("SES-1"));
    }

    @Test
    @DisplayName("50 concurrent duplicate requests from same participant confirm EXACTLY once")
    void shouldPreventDuplicateUnderConcurrency() throws Exception {
        int attempts = 50;
        ExecutorService executor = Executors.newFixedThreadPool(12);
        CountDownLatch startGun = new CountDownLatch(1);
        AtomicInteger confirmed = new AtomicInteger();
        AtomicInteger duplicates = new AtomicInteger();

        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < attempts; i++) {
                final int reqId = i;
                futures.add(executor.submit(() -> {
                    Participant sameUser = new Participant("P-DUP", "Same User", "dup@uni.edu");
                    try {
                        startGun.await();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    RegistrationStatus status = service
                            .register(new RegistrationRequest("REQ-" + reqId, sameUser, "SES-1"))
                            .getStatus();
                    if (status == RegistrationStatus.CONFIRMED) {
                        confirmed.incrementAndGet();
                    } else if (status == RegistrationStatus.DUPLICATE_REJECTED) {
                        duplicates.incrementAndGet();
                    }
                }));
            }
            startGun.countDown();
            for (Future<?> f : futures) {
                f.get(10, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }

        assertEquals(1, confirmed.get());
        assertEquals(attempts - 1, duplicates.get());
        assertEquals(1, sessionManager.getRegisteredCount("SES-1"));
    }
}
