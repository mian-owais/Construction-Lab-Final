package com.se423l.resume.parser;

import com.se423l.resume.model.ParsedResume;
import com.se423l.resume.model.ResumeFormat;
import com.se423l.resume.model.ResumeUpload;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Default text-based parser extracting normalized content, matched skills,
 * and presence of mandatory Education / Experience sections.
 */
public class DefaultResumeParser implements ResumeParser {

    @Override
    public ParsedResume parse(ResumeUpload upload, List<String> requiredSkills) {
        ResumeFormat format = ResumeFormat.fromFileName(upload.getFileName());
        String normalized = upload.getRawContent().trim().toLowerCase(Locale.ROOT);

        Set<String> detectedSkills = new LinkedHashSet<>();
        for (String skill : requiredSkills) {
            if (skill != null && !skill.isBlank()) {
                String cleanSkill = skill.trim().toLowerCase(Locale.ROOT);
                if (normalized.contains(cleanSkill)) {
                    detectedSkills.add(cleanSkill);
                }
            }
        }

        boolean hasEducation = normalized.contains("education")
                || normalized.contains("b.sc")
                || normalized.contains("bs ")
                || normalized.contains("bachelor")
                || normalized.contains("master")
                || normalized.contains("degree");

        boolean hasExperience = normalized.contains("experience")
                || normalized.contains("engineer")
                || normalized.contains("developer")
                || normalized.contains("intern");

        return new ParsedResume(
                upload.getFileName(),
                format,
                normalized,
                detectedSkills,
                hasEducation,
                hasExperience);
    }
}
