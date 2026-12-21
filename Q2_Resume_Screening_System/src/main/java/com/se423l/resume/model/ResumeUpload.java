package com.se423l.resume.model;

/**
 * Raw resume upload submitted for screening.
 */
public final class ResumeUpload {
    private final String fileName;
    private final String rawContent;

    public ResumeUpload(String fileName, String rawContent) {
        this.fileName = fileName;
        this.rawContent = rawContent;
    }

    public String getFileName() {
        return fileName;
    }

    public String getRawContent() {
        return rawContent;
    }
}
