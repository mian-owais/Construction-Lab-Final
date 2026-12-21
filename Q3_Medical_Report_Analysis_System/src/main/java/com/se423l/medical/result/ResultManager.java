package com.se423l.medical.result;

import com.se423l.medical.model.AnalysisResult;
import com.se423l.medical.model.ReportCategory;
import com.se423l.medical.model.SeverityLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Thread-safe repository and reporting module for analyzed medical reports.
 * Uses {@link ConcurrentHashMap} for lock-free safe writes from worker threads
 * and returns immutable snapshots to callers.
 */
public class ResultManager {
    private final Map<String, AnalysisResult> resultsByReportId = new ConcurrentHashMap<>();
    private final List<String> processingErrors = Collections.synchronizedList(new ArrayList<>());

    public void storeResult(AnalysisResult result) {
        if (result == null) {
            throw new IllegalArgumentException("AnalysisResult must not be null.");
        }
        resultsByReportId.put(result.getReportId(), result);
    }

    public void recordError(String fileName, String message) {
        processingErrors.add(fileName + " -> " + message);
    }

    public List<AnalysisResult> getAllResults() {
        List<AnalysisResult> snapshot = new ArrayList<>(resultsByReportId.values());
        snapshot.sort(Comparator.comparing(AnalysisResult::getProcessedAt)
                .thenComparing(AnalysisResult::getReportId));
        return Collections.unmodifiableList(snapshot);
    }

    public Map<ReportCategory, List<AnalysisResult>> groupByCategory() {
        Map<ReportCategory, List<AnalysisResult>> grouped = new EnumMap<>(ReportCategory.class);
        for (AnalysisResult result : getAllResults()) {
            grouped.computeIfAbsent(result.getCategory(), key -> new ArrayList<>()).add(result);
        }
        return Collections.unmodifiableMap(grouped);
    }

    public Map<SeverityLevel, Long> countBySeverity() {
        return getAllResults().stream()
                .collect(Collectors.groupingBy(AnalysisResult::getOverallSeverity, Collectors.counting()));
    }

    public List<String> getProcessingErrors() {
        synchronized (processingErrors) {
            return Collections.unmodifiableList(new ArrayList<>(processingErrors));
        }
    }
}
