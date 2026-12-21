package com.se423l.event.concurrency;

import com.se423l.event.model.RegistrationRecord;
import com.se423l.event.model.RegistrationRequest;
import com.se423l.event.model.RegistrationStatus;
import com.se423l.event.registration.RegistrationService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Producer-Consumer registration pipeline combining:
 * <ul>
 *   <li>Bounded {@link BlockingQueue} ({@link ArrayBlockingQueue}) for backpressure</li>
 *   <li>Named {@link ExecutorService} pools for producers and consumers</li>
 *   <li>{@link CompletableFuture} for asynchronous request completion and error mapping</li>
 *   <li>Clean poison-pill shutdown + {@code awaitTermination}</li>
 * </ul>
 */
public class RegistrationPipeline implements AutoCloseable {
    private final RegistrationService registrationService;
    private final BlockingQueue<QueuedRegistration> queue;
    private final ExecutorService producerExecutor;
    private final ExecutorService consumerExecutor;
    private final int consumerCount;
    private volatile boolean closed;

    public RegistrationPipeline(
            RegistrationService registrationService,
            int queueCapacity,
            int producerCount,
            int consumerCount) {
        if (queueCapacity < 1 || producerCount < 1 || consumerCount < 1) {
            throw new IllegalArgumentException("Queue capacity, producerCount, and consumerCount must all be >= 1.");
        }
        this.registrationService = Objects.requireNonNull(registrationService, "registrationService must not be null.");
        this.queue = new ArrayBlockingQueue<>(queueCapacity);
        this.consumerCount = consumerCount;
        this.producerExecutor = Executors.newFixedThreadPool(producerCount, namedThreadFactory("reg-producer-"));
        this.consumerExecutor = Executors.newFixedThreadPool(consumerCount, namedThreadFactory("reg-consumer-"));
        startConsumers();
    }

    private void startConsumers() {
        for (int i = 0; i < consumerCount; i++) {
            consumerExecutor.submit(this::consumeLoop);
        }
    }

    /**
     * Asynchronously enqueues a registration request onto the bounded queue and returns
     * a {@link CompletableFuture} completed by a consumer worker thread.
     */
    public CompletableFuture<RegistrationRecord> submitAsync(RegistrationRequest request) {
        Objects.requireNonNull(request, "request must not be null.");
        if (closed) {
            CompletableFuture<RegistrationRecord> rejected = new CompletableFuture<>();
            rejected.completeExceptionally(new IllegalStateException("RegistrationPipeline is already closed."));
            return rejected;
        }
        CompletableFuture<RegistrationRecord> resultFuture = new CompletableFuture<>();
        producerExecutor.submit(() -> enqueueRequest(request, resultFuture));
        return resultFuture;
    }

    public List<RegistrationRecord> processBatch(List<RegistrationRequest> requests) {
        List<CompletableFuture<RegistrationRecord>> futures = new ArrayList<>(requests.size());
        for (RegistrationRequest request : requests) {
            futures.add(submitAsync(request));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        return futures.stream().map(CompletableFuture::join).toList();
    }

    private void enqueueRequest(RegistrationRequest request, CompletableFuture<RegistrationRecord> resultFuture) {
        try {
            queue.put(QueuedRegistration.of(request, resultFuture));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            resultFuture.complete(failureRecord(request, "Producer interrupted while queuing request"));
        }
    }

    private void consumeLoop() {
        while (true) {
            try {
                QueuedRegistration item = queue.take();
                if (item.isPoisonPill()) {
                    return;
                }
                RegistrationRequest request = item.getRequest();
                try {
                    RegistrationRecord record = registrationService.register(request);
                    item.getFuture().complete(record);
                } catch (RuntimeException ex) {
                    item.getFuture().complete(failureRecord(request, ex.getMessage()));
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private RegistrationRecord failureRecord(RegistrationRequest request, String reason) {
        return new RegistrationRecord(
                request.getRequestId(),
                request.getParticipant().getParticipantId(),
                request.getSessionId(),
                RegistrationStatus.FAILED,
                reason == null ? "Unexpected registration failure" : reason,
                Thread.currentThread().getName(),
                Instant.now());
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        shutdownExecutor(producerExecutor);
        // Enqueue one poison pill per consumer only after all producers have finished.
        for (int i = 0; i < consumerCount; i++) {
            try {
                queue.put(QueuedRegistration.poisonPill());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        shutdownExecutor(consumerExecutor);
    }

    private void shutdownExecutor(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(15, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException ex) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private ThreadFactory namedThreadFactory(String prefix) {
        AtomicInteger counter = new AtomicInteger(1);
        return runnable -> {
            Thread thread = new Thread(runnable, prefix + counter.getAndIncrement());
            thread.setDaemon(false);
            return thread;
        };
    }
}
