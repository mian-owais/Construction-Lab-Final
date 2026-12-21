package com.se423l.resume.exception;

/**
 * Fail-fast exception thrown when an uploaded resume is empty, too short,
 * or missing mandatory sections (skills, education, experience).
 */
public class IncompleteResumeException extends ResumeScreeningException {
    public IncompleteResumeException(String message) {
        super(message);
    }
}
