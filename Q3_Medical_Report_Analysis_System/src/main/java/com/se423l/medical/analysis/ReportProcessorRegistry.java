package com.se423l.medical.analysis;

import com.se423l.medical.model.MedicalReport;
import com.se423l.medical.model.ReportCategory;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Registry decoupling report orchestration from concrete processor implementations.
 * Supports Open-Closed Principle: new categories register here without modifying the service.
 */
public class ReportProcessorRegistry {
    private final Map<ReportCategory, MedicalReportProcessor> processors = new EnumMap<>(ReportCategory.class);

    public void register(MedicalReportProcessor processor) {
        if (processor == null) {
            throw new IllegalArgumentException("Processor must not be null.");
        }
        processors.put(processor.getSupportedCategory(), processor);
    }

    public Optional<MedicalReportProcessor> resolveProcessor(MedicalReport report) {
        if (report == null) {
            return Optional.empty();
        }
        MedicalReportProcessor directMatch = processors.get(report.getDeclaredCategory());
        if (directMatch != null && directMatch.canProcess(report)) {
            return Optional.of(directMatch);
        }
        return processors.values().stream()
                .filter(processor -> processor.canProcess(report))
                .findFirst();
    }

    public static ReportProcessorRegistry createDefault() {
        ReportProcessorRegistry registry = new ReportProcessorRegistry();
        registry.register(new BloodTestReportProcessor());
        registry.register(new RadiologyReportProcessor());
        registry.register(new PathologyReportProcessor());
        return registry;
    }
}
