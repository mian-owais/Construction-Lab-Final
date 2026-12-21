package com.se423l.resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.se423l.resume.ai.AiEvaluationResult;
import com.se423l.resume.ai.AiEvaluator;
import com.se423l.resume.ai.ResilientAiEvaluator;
import com.se423l.resume.audit.InMemoryAuditTrail;
import com.se423l.resume.exception.AiEvaluationException;
import com.se423l.resume.model.AuditAction;
import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ParsedResume;
import com.se423l.resume.model.ResumeFormat;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Verifies fail-safe retry and fallback behavior when the AI evaluator throws transient errors.
 */
class ResilientAiEvaluatorTest {
    private final CandidateInfo candidate = new CandidateInfo("C-900", "Zainab Noor", "zainab@example.com", 3);
    private final ParsedResume parsed = new ParsedResume(
            "zainab.pdf", ResumeFormat.PDF, "java spring", Set.of("java", "spring"), true, true);

    @Test
    @DisplayName("Succeeds on retry when AI evaluator experiences one transient failure")
    void shouldRecoverAfterTransientFailure() {
        AiEvaluator delegate = mock(AiEvaluator.class);
        InMemoryAuditTrail auditTrail = new InMemoryAuditTrail();

        when(delegate.evaluate(any(), any()))
                .thenThrow(new AiEvaluationException("Temporary 503"))
                .thenReturn(new AiEvaluationResult(88.0, "Recovered", false));

        ResilientAiEvaluator resilient = new ResilientAiEvaluator(delegate, auditTrail, 2);
        AiEvaluationResult result = resilient.evaluate(candidate, parsed);

        assertFalse(result.isFallback());
        assertEquals(88.0, result.getScore(), 0.01);
        verify(delegate, times(2)).evaluate(candidate, parsed);
        assertEquals(1, auditTrail.getEvents().stream()
                .filter(e -> e.getAction() == AuditAction.AI_RETRY).count());
    }

    @Test
    @DisplayName("Falls back safely and logs audit event when all retries are exhausted")
    void shouldFallbackWhenRetriesExhausted() {
        AiEvaluator delegate = mock(AiEvaluator.class);
        InMemoryAuditTrail auditTrail = new InMemoryAuditTrail();

        when(delegate.evaluate(any(), any()))
                .thenThrow(new AiEvaluationException("Gateway timeout"));

        ResilientAiEvaluator resilient = new ResilientAiEvaluator(delegate, auditTrail, 2);
        AiEvaluationResult result = resilient.evaluate(candidate, parsed);

        assertTrue(result.isFallback());
        assertEquals(ResilientAiEvaluator.FALLBACK_SCORE, result.getScore(), 0.01);
        verify(delegate, times(3)).evaluate(candidate, parsed);
        assertTrue(auditTrail.getEvents().stream()
                .anyMatch(e -> e.getAction() == AuditAction.AI_FALLBACK_TRIGGERED));
    }
}
