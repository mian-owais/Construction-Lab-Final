package com.se423l.resume.exception;

/**
 * Fail-fast exception thrown when candidate metadata fails validation.
 */
public class InvalidCandidateException extends ResumeScreeningException {
    public InvalidCandidateException(String message) {
        super(message);
    }
}
