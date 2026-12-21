package com.se423l.medical.model;

import java.util.Locale;

/**
 * Supported file formats for uploaded medical reports.
 */
public enum ReportFormat {
    TXT(".txt"),
    CSV(".csv"),
    JSON(".json");

    private final String extension;

    ReportFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static ReportFormat fromFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name must not be null or blank.");
        }
        String normalized = fileName.trim().toLowerCase(Locale.ROOT);
        for (ReportFormat format : values()) {
            if (normalized.endsWith(format.extension)) {
                return format;
            }
        }
        throw new IllegalArgumentException("Unsupported medical report format for file: " + fileName);
    }
}
