package com.se423l.resume.parser;

import com.se423l.resume.model.ParsedResume;
import com.se423l.resume.model.ResumeUpload;
import java.util.List;

/**
 * Abstraction for parsing uploaded resumes into structured domain objects.
 * Decouples orchestration and tests from concrete parsing implementations.
 */
public interface ResumeParser {
    ParsedResume parse(ResumeUpload upload, List<String> requiredSkills);
}
