package com.se423l.event.concurrency;

import com.se423l.event.model.RegistrationRecord;
import com.se423l.event.model.RegistrationRequest;
import java.util.concurrent.CompletableFuture;

/**
 * Envelope placed on the bounded Producer-Consumer queue linking a request to
 * its asynchronous {@link CompletableFuture} result handle.
 */
final class QueuedRegistration {
    private static final QueuedRegistration POISON_PILL = new QueuedRegistration(null, null, true);

    private final RegistrationRequest request;
    private final CompletableFuture<RegistrationRecord> future;
    private final boolean poisonPill;

    private QueuedRegistration(
            RegistrationRequest request,
            CompletableFuture<RegistrationRecord> future,
            boolean poisonPill) {
        this.request = request;
        this.future = future;
        this.poisonPill = poisonPill;
    }

    static QueuedRegistration of(RegistrationRequest request, CompletableFuture<RegistrationRecord> future) {
        return new QueuedRegistration(request, future, false);
    }

    static QueuedRegistration poisonPill() {
        return POISON_PILL;
    }

    RegistrationRequest getRequest() {
        return request;
    }

    CompletableFuture<RegistrationRecord> getFuture() {
        return future;
    }

    boolean isPoisonPill() {
        return poisonPill;
    }
}
