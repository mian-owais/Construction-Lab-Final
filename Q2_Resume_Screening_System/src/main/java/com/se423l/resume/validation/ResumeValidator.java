package com.se423l.resume.validation;

import com.se423l.resume.exception.IncompleteResumeException;
import com.se423l.resume.model.ParsedResume;
import com.se423l.resume.model.ResumeFormat;
import com.se423l.resume.model.ResumeUpload;

/**
 * Fail-fast validator for raw uploads and parsed resume completeness.
 */
public class ResumeValidator {
    public static final int MIN_CONTENT_LENGTH = 20;
    public static final int MAX_CONTENT_LENGTH = 50_000;

    public ResumeFormat validateUpload(ResumeUpload upload) {
        if (upload == null) {
            throw new IncompleteResumeException("Resume upload must not be null.");
        }
        ResumeFormat format = ResumeFormat.fromFileName(upload.getFileName());
        String content = upload.getRawContent();
        if (content == null || content.isBlank()) {
            throw new IncompleteResumeException("Resume content must not be null or blank.");
        }
        int length = content.trim().length();
        if (length < MIN_CONTENT_LENGTH) {
            throw new IncompleteResumeException(String.format(
                    "Resume content is too short (%d chars); minimum required is %d.",
                    length, MIN_CONTENT_LENGTH));
        }
        if (length > MAX_CONTENT_LENGTH) {
            throw new IncompleteResumeException(String.format(
                    "Resume content exceeds maximum length (%d chars > %d).",
                    length, MAX_CONTENT_LENGTH));
        }
        return format;
    }

    public void validateParsedResume(ParsedResume parsed) {
        if (parsed == null) {
            throw new IncompleteResumeException("Parsed resume must not be null.");
        }
        if (!parsed.hasEducationSection()) {
            throw new IncompleteResumeException("Resume is missing required 'Education' section.");
        }
        if (!parsed.hasExperienceSection()) {
            throw new IncompleteResumeException("Resume is missing required 'Experience' section.");
        }
        if (parsed.getDetectedSkills().isEmpty()) {
            throw new IncompleteResumeException("Resume must list at least one recognizable skill.");
        }
    }
}
