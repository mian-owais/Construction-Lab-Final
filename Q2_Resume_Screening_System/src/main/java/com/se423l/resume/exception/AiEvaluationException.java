package com.se423l.resume.exception;

/**
 * Domain exception representing a transient or permanent failure during AI evaluation.
 */
public class AiEvaluationException extends ResumeScreeningException {
    public AiEvaluationException(String message) {
        super(message);
    }

    public AiEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}
