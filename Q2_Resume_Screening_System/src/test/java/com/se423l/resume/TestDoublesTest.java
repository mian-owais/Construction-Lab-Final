package com.se423l.resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.se423l.resume.ai.AiEvaluationResult;
import com.se423l.resume.ai.AiEvaluator;
import com.se423l.resume.audit.InMemoryAuditTrail;
import com.se423l.resume.exception.InvalidCandidateException;
import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ParsedResume;
import com.se423l.resume.model.ResumeUpload;
import com.se423l.resume.model.ScreeningResult;
import com.se423l.resume.model.ScreeningStatus;
import com.se423l.resume.parser.DefaultResumeParser;
import com.se423l.resume.parser.ResumeParser;
import com.se423l.resume.scoring.WeightedScoringPolicy;
import com.se423l.resume.service.ResumeScreeningService;
import com.se423l.resume.validation.CandidateValidator;
import com.se423l.resume.validation.ResumeValidator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Demonstrates all three required test doubles between the ResumeParser and
 * AiEvaluator components:
 *   1. Stub (hand-written fixed-response double)
 *   2. Spy  (Mockito.spy wrapping real DefaultResumeParser)
 *   3. Mock (Mockito.mock verifying exact interaction contracts)
 */
class TestDoublesTest {
    private static final List<String> SKILLS = List.of("Java", "Spring", "SQL");
    private static final String VALID_RESUME =
            "Education: BS Software Engineering. Experience: Java developer using Spring and SQL.";

    /** Hand-written STUB returning a deterministic AI score with no external calls. */
    private static class FixedScoreAiStub implements AiEvaluator {
        private final double fixedScore;

        FixedScoreAiStub(double fixedScore) {
            this.fixedScore = fixedScore;
        }

        @Override
        public AiEvaluationResult evaluate(CandidateInfo candidate, ParsedResume parsedResume) {
            return new AiEvaluationResult(fixedScore, "Stubbed AI response", false);
        }
    }

    @Test
    @DisplayName("STUB: Uses hand-written AiEvaluator stub for deterministic score calculation")
    void testWithHandWrittenStub() {
        InMemoryAuditTrail auditTrail = new InMemoryAuditTrail();
        ResumeScreeningService service = new ResumeScreeningService(
                new CandidateValidator(),
                new ResumeValidator(),
                new DefaultResumeParser(),
                new FixedScoreAiStub(80.0),
                new WeightedScoringPolicy(),
                auditTrail);

        CandidateInfo candidate = new CandidateInfo("C-STUB", "Sana Malik", "sana@example.com", 5);
        ScreeningResult result = service.screenCandidate(candidate, new ResumeUpload("sana.pdf", VALID_RESUME), SKILLS);

        // skills=100*0.50 (50) + exp=50*0.20 (10) + ai=80*0.30 (24) = 84.0
        assertEquals(84.0, result.getTotalScore(), 0.01);
        assertEquals(ScreeningStatus.SHORTLISTED, result.getStatus());
    }

    @Test
    @DisplayName("SPY: Verifies real DefaultResumeParser runs once and passes parsed skills to AI mock")
    void testWithParserSpyAndAiMock() {
        ResumeParser parserSpy = spy(new DefaultResumeParser());
        AiEvaluator aiMock = mock(AiEvaluator.class);
        InMemoryAuditTrail auditTrail = new InMemoryAuditTrail();

        when(aiMock.evaluate(any(CandidateInfo.class), any(ParsedResume.class)))
                .thenReturn(new AiEvaluationResult(90.0, "Mocked AI response", false));

        ResumeScreeningService service = new ResumeScreeningService(
                new CandidateValidator(),
                new ResumeValidator(),
                parserSpy,
                aiMock,
                new WeightedScoringPolicy(),
                auditTrail);

        CandidateInfo candidate = new CandidateInfo("C-SPY", "Usman Ali", "usman@example.com", 4);
        ResumeUpload upload = new ResumeUpload("usman.docx", VALID_RESUME);

        ScreeningResult result = service.screenCandidate(candidate, upload, SKILLS);

        assertEquals(ScreeningStatus.SHORTLISTED, result.getStatus());
        verify(parserSpy, times(1)).parse(eq(upload), eq(SKILLS));

        ArgumentCaptor<ParsedResume> parsedCaptor = ArgumentCaptor.forClass(ParsedResume.class);
        verify(aiMock, times(1)).evaluate(eq(candidate), parsedCaptor.capture());
        assertEquals(3, parsedCaptor.getValue().getDetectedSkills().size());
    }

    @Test
    @DisplayName("MOCK: Verifies parser and AI evaluator are NEVER called when fail-fast validation rejects")
    void testFailFastPreventsDownstreamCalls() {
        ResumeParser parserMock = mock(ResumeParser.class);
        AiEvaluator aiMock = mock(AiEvaluator.class);
        InMemoryAuditTrail auditTrail = new InMemoryAuditTrail();

        ResumeScreeningService service = new ResumeScreeningService(
                new CandidateValidator(),
                new ResumeValidator(),
                parserMock,
                aiMock,
                new WeightedScoringPolicy(),
                auditTrail);

        CandidateInfo invalidCandidate = new CandidateInfo("C-BAD", "", "not-an-email", -2);
        ResumeUpload upload = new ResumeUpload("bad.txt", VALID_RESUME);

        assertThrows(InvalidCandidateException.class,
                () -> service.screenCandidate(invalidCandidate, upload, SKILLS));

        verify(parserMock, never()).parse(any(), any());
        verify(aiMock, never()).evaluate(any(), any());
    }
}
