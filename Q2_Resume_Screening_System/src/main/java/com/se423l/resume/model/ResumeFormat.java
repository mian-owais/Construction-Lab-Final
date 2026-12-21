package com.se423l.resume.model;

import com.se423l.resume.exception.UnsupportedFormatException;
import java.util.Locale;

/**
 * Supported resume file formats. Centralizes extension validation so format
 * checking is never duplicated across services.
 */
public enum ResumeFormat {
    TXT(".txt"),
    PDF(".pdf"),
    DOCX(".docx");

    private final String extension;

    ResumeFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static ResumeFormat fromFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new UnsupportedFormatException("Resume file name must not be null or blank.");
        }
        String normalized = fileName.trim().toLowerCase(Locale.ROOT);
        for (ResumeFormat format : values()) {
            if (normalized.endsWith(format.extension)) {
                return format;
            }
        }
        throw new UnsupportedFormatException(
                "Unsupported resume format: '" + fileName + "'. Supported formats: .txt, .pdf, .docx");
    }
}
