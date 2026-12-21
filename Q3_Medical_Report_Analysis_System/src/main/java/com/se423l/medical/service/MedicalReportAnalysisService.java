package com.se423l.medical.service;

import com.se423l.medical.analysis.MedicalReportProcessor;
import com.se423l.medical.analysis.ReportProcessorRegistry;
import com.se423l.medical.model.AnalysisResult;
import com.se423l.medical.model.MedicalReport;
import com.se423l.medical.result.ResultManager;
import com.se423l.medical.upload.ReportUploadManager;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Coordinates upload/parsing, category-specific analysis, and thread-safe result
 * aggregation using a bounded fixed thread pool ({@link ExecutorService}).
 */
public class MedicalReportAnalysisService {
    private final ReportUploadManager uploadManager;
    private final ReportProcessorRegistry processorRegistry;
    private final ResultManager resultManager;
    private final int workerThreadCount;

    public MedicalReportAnalysisService(
            ReportUploadManager uploadManager,
            ReportProcessorRegistry processorRegistry,
            ResultManager resultManager,
            int workerThreadCount) {
        if (workerThreadCount < 1) {
            throw new IllegalArgumentException("workerThreadCount must be >= 1.");
        }
        this.uploadManager = uploadManager;
        this.processorRegistry = processorRegistry;
        this.resultManager = resultManager;
        this.workerThreadCount = workerThreadCount;
    }

    public List<AnalysisResult> analyzeFilesConcurrently(List<Path> reportFiles) {
        ExecutorService executor = Executors.newFixedThreadPool(workerThreadCount, namedThreadFactory("med-worker-"));
        List<Future<Optional<AnalysisResult>>> futures = new ArrayList<>();

        try {
            for (Path file : reportFiles) {
                Callable<Optional<AnalysisResult>> task = () -> processSingleFile(file);
                futures.add(executor.submit(task));
            }
            collectFutures(futures);
        } finally {
            shutdownGracefully(executor);
        }
        return resultManager.getAllResults();
    }

    private Optional<AnalysisResult> processSingleFile(Path file) {
        try {
            MedicalReport report = uploadManager.uploadFromFile(file);
            MedicalReportProcessor processor = processorRegistry.resolveProcessor(report)
                    .orElseThrow(() -> new IllegalStateException(
                            "No processor registered for category: " + report.getDeclaredCategory()));
            AnalysisResult result = processor.process(report);
            resultManager.storeResult(result);
            return Optional.of(result);
        } catch (IOException | RuntimeException ex) {
            resultManager.recordError(file.getFileName().toString(), ex.getMessage());
            return Optional.empty();
        }
    }

    private void collectFutures(List<Future<Optional<AnalysisResult>>> futures) {
        for (Future<Optional<AnalysisResult>> future : futures) {
            try {
                future.get();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                resultManager.recordError("batch-runner", "Interrupted while waiting for worker result.");
                break;
            } catch (ExecutionException ex) {
                resultManager.recordError("batch-runner", "Worker execution failed: " + ex.getCause().getMessage());
            }
        }
    }

    private void shutdownGracefully(ExecutorService executor) {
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
