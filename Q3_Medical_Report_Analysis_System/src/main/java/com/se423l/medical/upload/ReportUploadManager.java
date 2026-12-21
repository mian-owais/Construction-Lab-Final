package com.se423l.medical.upload;

import com.se423l.medical.model.MedicalReport;
import com.se423l.medical.model.ReportCategory;
import com.se423l.medical.model.ReportFormat;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Upload and ingestion module responsible for validating report files,
 * selecting the matching {@link ReportParser}, and constructing immutable
 * {@link MedicalReport} objects.
 */
public class ReportUploadManager {
    private final Map<ReportFormat, ReportParser> parsers = new EnumMap<>(ReportFormat.class);

    public ReportUploadManager() {
        registerParser(new TextReportParser());
        registerParser(new CsvReportParser());
        registerParser(new JsonReportParser());
    }

    public final void registerParser(ReportParser parser) {
        if (parser == null) {
            throw new IllegalArgumentException("Parser must not be null.");
        }
        parsers.put(parser.supportedFormat(), parser);
    }

    public MedicalReport uploadFromFile(Path filePath) throws IOException {
        if (filePath == null || !Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("Medical report file does not exist: " + filePath);
        }
        String fileName = filePath.getFileName().toString();
        String rawContent = Files.readString(filePath, StandardCharsets.UTF_8);
        return uploadFromContent(fileName, rawContent);
    }

    public MedicalReport uploadFromContent(String fileName, String rawContent) {
        ReportFormat format = ReportFormat.fromFileName(fileName);
        ReportParser parser = parsers.get(format);
        if (parser == null) {
            throw new IllegalStateException("No parser registered for format: " + format);
        }
        Map<String, String> fields = parser.parseFields(rawContent);
        String reportId = fields.getOrDefault("report_id", "RPT-" + UUID.randomUUID().toString().substring(0, 8));
        String patientId = fields.getOrDefault("patient_id", "UNKNOWN-PATIENT");
        ReportCategory category = detectDeclaredCategory(fields, rawContent);
        return new MedicalReport(
                reportId,
                patientId,
                fileName,
                format,
                category,
                rawContent,
                fields,
                Instant.now());
    }

    private ReportCategory detectDeclaredCategory(Map<String, String> fields, String rawContent) {
        String declared = fields.getOrDefault("type", fields.getOrDefault("category", ""))
                .trim()
                .toUpperCase(Locale.ROOT);
        if (declared.contains("BLOOD")) {
            return ReportCategory.BLOOD_TEST;
        }
        if (declared.contains("RADIO") || declared.contains("XRAY") || declared.contains("MRI") || declared.contains("CT")) {
            return ReportCategory.RADIOLOGY;
        }
        if (declared.contains("PATH") || declared.contains("BIOPSY") || declared.contains("HISTO")) {
            return ReportCategory.PATHOLOGY;
        }

        String lower = rawContent.toLowerCase(Locale.ROOT);
        if (lower.contains("hemoglobin") || lower.contains("wbc") || lower.contains("glucose")) {
            return ReportCategory.BLOOD_TEST;
        }
        if (lower.contains("radiology") || lower.contains("modality") || lower.contains("nodule") || lower.contains("fracture")) {
            return ReportCategory.RADIOLOGY;
        }
        if (lower.contains("pathology") || lower.contains("biopsy") || lower.contains("histology") || lower.contains("malignancy")) {
            return ReportCategory.PATHOLOGY;
        }
        return ReportCategory.UNKNOWN;
    }
}
