package com.se423l.medical;

import com.se423l.medical.analysis.ReportProcessorRegistry;
import com.se423l.medical.model.AnalysisFinding;
import com.se423l.medical.model.AnalysisResult;
import com.se423l.medical.model.ReportCategory;
import com.se423l.medical.result.ResultManager;
import com.se423l.medical.service.MedicalReportAnalysisService;
import com.se423l.medical.upload.ReportUploadManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * CLI entry point demonstrating multi-format, multi-category concurrent
 * processing of medical reports using a fixed thread pool.
 */
public class Main {
    private static final int DEFAULT_THREADS = 4;

    public static void main(String[] args) throws IOException {
        Path reportsDir = args.length > 0 ? Path.of(args[0]) : Path.of("sample-reports");
        List<Path> files = discoverReportFiles(reportsDir);

        System.out.println("=================================================================");
        System.out.println("  AI-Based Medical Report Analysis System (SE423L Q3 Demo)");
        System.out.println("=================================================================");
        System.out.printf("Started at   : %s%n", Instant.now());
        System.out.printf("Reports dir  : %s%n", reportsDir.toAbsolutePath());
        System.out.printf("Files queued : %d%n", files.size());
        System.out.printf("Thread pool  : %d worker threads%n%n", DEFAULT_THREADS);

        ReportUploadManager uploadManager = new ReportUploadManager();
        ReportProcessorRegistry registry = ReportProcessorRegistry.createDefault();
        ResultManager resultManager = new ResultManager();
        MedicalReportAnalysisService service =
                new MedicalReportAnalysisService(uploadManager, registry, resultManager, DEFAULT_THREADS);

        long batchStart = System.nanoTime();
        List<AnalysisResult> results = service.analyzeFilesConcurrently(files);
        long batchElapsedMillis = (System.nanoTime() - batchStart) / 1_000_000L;

        printDetailedResults(results);
        printCategorySummary(resultManager);
        printErrors(resultManager);

        System.out.println("-----------------------------------------------------------------");
        System.out.printf("Completed %d report(s) in %d ms (parallel speedup vs ~%d ms sequential).%n",
                results.size(), batchElapsedMillis, results.size() * 150L);
        System.out.printf("Severity breakdown: %s%n", resultManager.countBySeverity());
        System.out.println("=================================================================");
    }

    private static List<Path> discoverReportFiles(Path directory) throws IOException {
        if (!Files.isDirectory(directory)) {
            throw new IllegalArgumentException("Sample reports directory not found: " + directory.toAbsolutePath());
        }
        try (Stream<Path> stream = Files.list(directory)) {
            return stream.filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        }
    }

    private static void printDetailedResults(List<AnalysisResult> results) {
        System.out.println("--- Concurrent Processing Timeline ---");
        for (AnalysisResult result : results) {
            System.out.printf("[%s] thread=%-12s report=%-10s patient=%-7s category=%-16s severity=%-8s (%d ms)%n",
                    result.getProcessedAt(),
                    result.getProcessedByThread(),
                    result.getReportId(),
                    result.getPatientId(),
                    result.getCategory(),
                    result.getOverallSeverity(),
                    result.getDurationMillis());
            System.out.printf("  File    : %s%n", result.getSourceFileName());
            System.out.printf("  Summary : %s%n", result.getSummary());
            for (AnalysisFinding finding : result.getFindings()) {
                System.out.printf("    - %s%n", finding);
            }
            System.out.println();
        }
    }

    private static void printCategorySummary(ResultManager resultManager) {
        System.out.println("--- Categorized Result Summary ---");
        for (Map.Entry<ReportCategory, List<AnalysisResult>> entry : resultManager.groupByCategory().entrySet()) {
            System.out.printf("  %s (%d): %s%n",
                    entry.getKey().getDisplayName(),
                    entry.getValue().size(),
                    entry.getValue().stream().map(AnalysisResult::getReportId).toList());
        }
        System.out.println();
    }

    private static void printErrors(ResultManager resultManager) {
        List<String> errors = resultManager.getProcessingErrors();
        if (!errors.isEmpty()) {
            System.out.println("--- Rejected / Failed Reports ---");
            for (String error : errors) {
                System.out.println("  ! " + error);
            }
            System.out.println();
        }
    }
}
