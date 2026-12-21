package com.se423l.event;

import com.se423l.event.concurrency.RegistrationPipeline;
import com.se423l.event.model.ConferenceSession;
import com.se423l.event.model.Participant;
import com.se423l.event.model.RegistrationRecord;
import com.se423l.event.model.RegistrationRequest;
import com.se423l.event.record.InMemoryRegistrationRecordRepository;
import com.se423l.event.record.RegistrationRecordRepository;
import com.se423l.event.registration.RegistrationService;
import com.se423l.event.session.SessionManager;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * CLI demonstration of concurrent conference registrations processed through a
 * bounded Producer-Consumer queue, ExecutorService thread pools, CompletableFuture,
 * and per-session ReentrantLock capacity guards.
 */
public class Main {
    public static void main(String[] args) {
        SessionManager sessionManager = new SessionManager();
        sessionManager.addSession(new ConferenceSession("SES-AI", "Applied AI Systems", 5));
        sessionManager.addSession(new ConferenceSession("SES-CLOUD", "Cloud-Native Java", 4));

        RegistrationRecordRepository repository = new InMemoryRegistrationRecordRepository();
        RegistrationService registrationService = new RegistrationService(sessionManager, repository);

        List<RegistrationRequest> requests = buildDemoRequests();

        System.out.println("=================================================================");
        System.out.println("  University Event Registration System (SE423L Q1 Demo)");
        System.out.println("=================================================================");
        System.out.printf("Started at       : %s%n", Instant.now());
        System.out.printf("Submitted reqs   : %d (includes duplicates + overflow traffic)%n", requests.size());
        System.out.printf("Pipeline config  : queue=16, producers=4, consumers=4%n%n");

        List<RegistrationRecord> results;
        long startNanos = System.nanoTime();
        try (RegistrationPipeline pipeline = new RegistrationPipeline(registrationService, 16, 4, 4)) {
            results = pipeline.processBatch(requests);
        }
        long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;

        System.out.println("--- Registration Outcomes ---");
        for (RegistrationRecord record : results) {
            System.out.printf("[%s] thread=%-14s req=%-7s participant=%-5s session=%-9s status=%-18s%n",
                    record.getRecordedAt(),
                    record.getProcessedByThread(),
                    record.getRequestId(),
                    record.getParticipantId(),
                    record.getSessionId(),
                    record.getStatus());
        }

        System.out.println("\n--- Final Session Occupancy ---");
        for (ConferenceSession session : sessionManager.getAllSessions()) {
            System.out.printf("  %-9s (%-20s): %d / %d seats filled (remaining=%d)%n",
                    session.getSessionId(),
                    session.getTitle(),
                    sessionManager.getRegisteredCount(session.getSessionId()),
                    session.getCapacity(),
                    sessionManager.getRemainingSeats(session.getSessionId()));
        }

        System.out.println("\n--- Status Summary ---");
        System.out.printf("  Counts : %s%n", repository.countByStatus());
        System.out.printf("  Elapsed: %d ms%n", elapsedMillis);
        System.out.println("=================================================================");
    }

    private static List<RegistrationRequest> buildDemoRequests() {
        List<RegistrationRequest> requests = new ArrayList<>();
        // 10 distinct participants trying to book a 5-seat AI session
        for (int i = 1; i <= 10; i++) {
            Participant p = new Participant("P-" + i, "Student " + i, "student" + i + "@uni.edu");
            requests.add(new RegistrationRequest("REQ-A" + i, p, "SES-AI"));
        }
        // Duplicate registrations for P-1 and P-2 on SES-AI
        requests.add(new RegistrationRequest("REQ-D1",
                new Participant("P-1", "Student 1", "student1@uni.edu"), "SES-AI"));
        requests.add(new RegistrationRequest("REQ-D2",
                new Participant("P-2", "Student 2", "student2@uni.edu"), "SES-AI"));
        // 6 distinct participants competing for a 4-seat Cloud session
        for (int i = 1; i <= 6; i++) {
            Participant p = new Participant("P-" + i, "Student " + i, "student" + i + "@uni.edu");
            requests.add(new RegistrationRequest("REQ-C" + i, p, "SES-CLOUD"));
        }
        return requests;
    }
}
