package com.se423l.resume.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable parsed resume representation returned by {@link com.se423l.resume.parser.ResumeParser}.
 */
public final class ParsedResume {
    private final String fileName;
    private final ResumeFormat format;
    private final String normalizedText;
    private final Set<String> detectedSkills;
    private final boolean hasEducationSection;
    private final boolean hasExperienceSection;

    public ParsedResume(
            String fileName,
            ResumeFormat format,
            String normalizedText,
            Set<String> detectedSkills,
            boolean hasEducationSection,
            boolean hasExperienceSection) {
        this.fileName = Objects.requireNonNull(fileName, "fileName must not be null.");
        this.format = Objects.requireNonNull(format, "format must not be null.");
        this.normalizedText = Objects.requireNonNull(normalizedText, "normalizedText must not be null.");
        this.detectedSkills = Collections.unmodifiableSet(
                new LinkedHashSet<>(Objects.requireNonNull(detectedSkills, "detectedSkills must not be null.")));
        this.hasEducationSection = hasEducationSection;
        this.hasExperienceSection = hasExperienceSection;
    }

    public String getFileName() {
        return fileName;
    }

    public ResumeFormat getFormat() {
        return format;
    }

    public String getNormalizedText() {
        return normalizedText;
    }

    public Set<String> getDetectedSkills() {
        return detectedSkills;
    }

    public boolean hasEducationSection() {
        return hasEducationSection;
    }

    public boolean hasExperienceSection() {
        return hasExperienceSection;
    }
}
