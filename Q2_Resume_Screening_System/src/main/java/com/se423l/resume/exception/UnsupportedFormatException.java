package com.se423l.resume.exception;

/**
 * Fail-fast exception thrown when a resume file uses an unsupported extension.
 */
public class UnsupportedFormatException extends ResumeScreeningException {
    public UnsupportedFormatException(String message) {
        super(message);
    }
}
