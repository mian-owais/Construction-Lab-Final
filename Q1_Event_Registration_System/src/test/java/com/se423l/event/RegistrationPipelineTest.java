package com.se423l.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.se423l.event.concurrency.RegistrationPipeline;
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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests the bounded Producer-Consumer + CompletableFuture pipeline end to end.
 */
class RegistrationPipelineTest {

    @Test
    @DisplayName("Producer-Consumer pipeline enforces capacity and deduplicates asynchronously")
    void shouldProcessConcurrentBatchWithinCapacity() {
        SessionManager sessionManager = new SessionManager();
        sessionManager.addSession(new ConferenceSession("SES-A", "Concurrency 101", 5));
        InMemoryRegistrationRecordRepository repository = new InMemoryRegistrationRecordRepository();
        RegistrationService service = new RegistrationService(sessionManager, repository);

        List<RegistrationRequest> requests = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            Participant p = new Participant("P-" + i, "Student " + i, "s" + i + "@uni.edu");
            requests.add(new RegistrationRequest("REQ-" + i, p, "SES-A"));
        }
        // Duplicate attempt for P-1
        requests.add(new RegistrationRequest("REQ-DUP",
                new Participant("P-1", "Student 1", "s1@uni.edu"), "SES-A"));

        List<RegistrationRecord> results;
        try (RegistrationPipeline pipeline = new RegistrationPipeline(service, 8, 4, 4)) {
            results = pipeline.processBatch(requests);
        }

        assertEquals(21, results.size());
        assertEquals(5, sessionManager.getRegisteredCount("SES-A"));
        assertEquals(5L, results.stream().filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED).count());
        assertEquals(15L + 1L, results.stream()
                .filter(r -> r.getStatus() == RegistrationStatus.SESSION_FULL
                        || r.getStatus() == RegistrationStatus.DUPLICATE_REJECTED)
                .count());
        assertEquals(21, repository.findAll().size());
    }

    @Test
    @DisplayName("Submitting to a closed pipeline fails the returned CompletableFuture cleanly")
    void shouldRejectSubmissionAfterClose() {
        SessionManager sessionManager = new SessionManager();
        sessionManager.addSession(new ConferenceSession("SES-A", "Concurrency 101", 5));
        RegistrationService service = new RegistrationService(
                sessionManager, new InMemoryRegistrationRecordRepository());

        RegistrationPipeline pipeline = new RegistrationPipeline(service, 4, 1, 1);
        pipeline.close();

        RegistrationRequest req = new RegistrationRequest(
                "REQ-LATE", new Participant("P-1", "Late User", "late@uni.edu"), "SES-A");
        CompletableFuture<RegistrationRecord> future = pipeline.submitAsync(req);

        assertThrows(CompletionException.class, future::join);
    }
}
