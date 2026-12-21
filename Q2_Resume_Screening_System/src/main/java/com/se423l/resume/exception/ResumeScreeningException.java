package com.se423l.resume.exception;

/**
 * Base runtime exception for domain failures inside the Resume Screening System.
 */
public class ResumeScreeningException extends RuntimeException {
    public ResumeScreeningException(String message) {
        super(message);
    }

    public ResumeScreeningException(String message, Throwable cause) {
        super(message, cause);
    }
}
