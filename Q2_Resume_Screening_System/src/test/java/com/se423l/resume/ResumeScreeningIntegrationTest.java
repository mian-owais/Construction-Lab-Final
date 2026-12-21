package com.se423l.resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.se423l.resume.ai.HeuristicAiEvaluator;
import com.se423l.resume.ai.ResilientAiEvaluator;
import com.se423l.resume.audit.InMemoryAuditTrail;
import com.se423l.resume.exception.IncompleteResumeException;
import com.se423l.resume.exception.UnsupportedFormatException;
import com.se423l.resume.model.AuditAction;
import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ResumeUpload;
import com.se423l.resume.model.ScreeningResult;
import com.se423l.resume.model.ScreeningStatus;
import com.se423l.resume.parser.DefaultResumeParser;
import com.se423l.resume.scoring.WeightedScoringPolicy;
import com.se423l.resume.service.ResumeScreeningService;
import com.se423l.resume.validation.CandidateValidator;
import com.se423l.resume.validation.ResumeValidator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * End-to-end integration tests verifying collaboration between real validation,
 * parsing, resilient AI evaluation, scoring, and audit trail modules.
 */
class ResumeScreeningIntegrationTest {
    private static final List<String> REQUIRED_SKILLS = List.of("Java", "Spring", "SQL", "Git");
    private InMemoryAuditTrail auditTrail;
    private ResumeScreeningService service;

    @BeforeEach
    void setUp() {
        auditTrail = new InMemoryAuditTrail();
        service = new ResumeScreeningService(
                new CandidateValidator(),
                new ResumeValidator(),
                new DefaultResumeParser(),
                new ResilientAiEvaluator(new HeuristicAiEvaluator(), auditTrail, 2),
                new WeightedScoringPolicy(),
                auditTrail);
    }

    @Test
    @DisplayName("Full pipeline shortlists strong candidate and records parse + completion audit events")
    void endToEndShortlistFlow() {
        CandidateInfo candidate = new CandidateInfo("INT-1", "Ayesha Khan", "ayesha@example.com", 5);
        ResumeUpload upload = new ResumeUpload("ayesha.pdf",
                "Education: BS Software Engineering. Experience: 5 years Java developer "
                        + "building Spring microservices backed by SQL databases and Git workflows.");

        ScreeningResult result = service.screenCandidate(candidate, upload, REQUIRED_SKILLS);

        assertEquals(ScreeningStatus.SHORTLISTED, result.getStatus());
        assertFalse(result.isUsedAiFallback());
        assertEquals(100.0, result.getSkillScore(), 0.01);
        assertTrue(result.getTotalScore() >= 70.0);
        assertTrue(auditTrail.getEvents().stream().anyMatch(e -> e.getAction() == AuditAction.RESUME_PARSED));
        assertTrue(auditTrail.getEvents().stream().anyMatch(e -> e.getAction() == AuditAction.SCREENING_COMPLETED));
    }

    @Test
    @DisplayName("Full pipeline rejects unsupported format fail-fast and records VALIDATION_FAILED")
    void endToEndUnsupportedFormatRejection() {
        CandidateInfo candidate = new CandidateInfo("INT-2", "Bilal Ahmed", "bilal@example.com", 3);
        ResumeUpload upload = new ResumeUpload("bilal.zip",
                "Education: BS CS. Experience: Java developer with Spring and SQL.");

        assertThrows(UnsupportedFormatException.class,
                () -> service.screenCandidate(candidate, upload, REQUIRED_SKILLS));
        assertTrue(auditTrail.getEvents().stream().anyMatch(e -> e.getAction() == AuditAction.VALIDATION_FAILED));
    }

    @Test
    @DisplayName("Full pipeline rejects incomplete resume missing Education section")
    void endToEndIncompleteResumeRejection() {
        CandidateInfo candidate = new CandidateInfo("INT-3", "Hira Tariq", "hira@example.com", 2);
        ResumeUpload upload = new ResumeUpload("hira.txt",
                "Experience: Junior developer skilled in Java, SQL, and Git.");

        assertThrows(IncompleteResumeException.class,
                () -> service.screenCandidate(candidate, upload, REQUIRED_SKILLS));
        assertTrue(auditTrail.getEvents().stream().anyMatch(e -> e.getAction() == AuditAction.VALIDATION_FAILED));
    }

    @Test
    @DisplayName("Full pipeline degrades gracefully to MANUAL_REVIEW_FALLBACK on AI outage")
    void endToEndAiOutageFallback() {
        CandidateInfo candidate = new CandidateInfo("INT-4", "Omar Raza", "omar@example.com", 4);
        ResumeUpload upload = new ResumeUpload("omar.docx",
                "Education: BS CS. Experience: Java engineer with Spring, SQL, Git. SIMULATE_AI_FAILURE");

        ScreeningResult result = service.screenCandidate(candidate, upload, REQUIRED_SKILLS);

        assertEquals(ScreeningStatus.MANUAL_REVIEW_FALLBACK, result.getStatus());
        assertTrue(result.isUsedAiFallback());
        assertTrue(auditTrail.getEvents().stream().anyMatch(e -> e.getAction() == AuditAction.AI_FALLBACK_TRIGGERED));
    }
}
