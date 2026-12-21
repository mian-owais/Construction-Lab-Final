package com.se423l.resume.service;

import com.se423l.resume.ai.AiEvaluationResult;
import com.se423l.resume.ai.AiEvaluator;
import com.se423l.resume.audit.AuditLogger;
import com.se423l.resume.exception.ResumeScreeningException;
import com.se423l.resume.model.AuditAction;
import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ParsedResume;
import com.se423l.resume.model.ResumeUpload;
import com.se423l.resume.model.ScreeningResult;
import com.se423l.resume.model.ScreeningStatus;
import com.se423l.resume.parser.ResumeParser;
import com.se423l.resume.scoring.ScoringPolicy;
import com.se423l.resume.validation.CandidateValidator;
import com.se423l.resume.validation.ResumeValidator;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Coordinates the refactored resume screening pipeline with explicit boundaries:
 * <ul>
 *   <li><b>Fail-Fast:</b> Invalid candidate info, unsupported formats, and incomplete resumes
 *       are rejected immediately with domain exceptions and audit entries before parsing/AI calls.</li>
 *   <li><b>Fail-Safe:</b> Transient AI evaluation failures are handled by {@link ResilientAiEvaluator}
 *       with retry and safe fallback to {@link ScreeningStatus#MANUAL_REVIEW_FALLBACK}.</li>
 * </ul>
 */
public class ResumeScreeningService {
    private static final Logger LOGGER = Logger.getLogger(ResumeScreeningService.class.getName());

    private final CandidateValidator candidateValidator;
    private final ResumeValidator resumeValidator;
    private final ResumeParser resumeParser;
    private final AiEvaluator aiEvaluator;
    private final ScoringPolicy scoringPolicy;
    private final AuditLogger auditLogger;

    public ResumeScreeningService(
            CandidateValidator candidateValidator,
            ResumeValidator resumeValidator,
            ResumeParser resumeParser,
            AiEvaluator aiEvaluator,
            ScoringPolicy scoringPolicy,
            AuditLogger auditLogger) {
        this.candidateValidator = Objects.requireNonNull(candidateValidator, "candidateValidator must not be null.");
        this.resumeValidator = Objects.requireNonNull(resumeValidator, "resumeValidator must not be null.");
        this.resumeParser = Objects.requireNonNull(resumeParser, "resumeParser must not be null.");
        this.aiEvaluator = Objects.requireNonNull(aiEvaluator, "aiEvaluator must not be null.");
        this.scoringPolicy = Objects.requireNonNull(scoringPolicy, "scoringPolicy must not be null.");
        this.auditLogger = Objects.requireNonNull(auditLogger, "auditLogger must not be null.");
    }

    public ScreeningResult screenCandidate(
            CandidateInfo candidate, ResumeUpload upload, List<String> requiredSkills) {
        String candidateId = candidate == null ? "UNKNOWN" : candidate.getCandidateId();

        // 1. Fail-fast validation before touching parser or AI evaluator.
        try {
            candidateValidator.validate(candidate);
            resumeValidator.validateUpload(upload);
        } catch (ResumeScreeningException ex) {
            recordValidationRejection(candidateId, "Fail-fast rejection", ex.getMessage());
            throw ex;
        }

        // 2. Parse resume & validate mandatory completeness sections.
        ParsedResume parsed = resumeParser.parse(upload, requiredSkills);
        assert parsed != null : "Invariant violation: ResumeParser returned null after valid upload";

        try {
            resumeValidator.validateParsedResume(parsed);
        } catch (ResumeScreeningException ex) {
            recordValidationRejection(candidate.getCandidateId(), "Incomplete resume rejected", ex.getMessage());
            throw ex;
        }

        auditLogger.record(candidate.getCandidateId(), AuditAction.RESUME_PARSED, "OK",
                "Format=" + parsed.getFormat() + ", matchedSkills=" + parsed.getDetectedSkills());

        // 3. Evaluate via AI (fail-safe when wrapped with ResilientAiEvaluator).
        AiEvaluationResult aiResult = aiEvaluator.evaluate(candidate, parsed);
        assert aiResult != null : "Invariant violation: AiEvaluator returned null";
        assert aiResult.getScore() >= 0.0 && aiResult.getScore() <= 100.0
                : "Invariant violation: AI score out of [0, 100]: " + aiResult.getScore();

        // 4. Compute weighted score and classify outcome.
        double skillScore = scoringPolicy.calculateSkillScore(parsed, requiredSkills);
        double experienceScore = scoringPolicy.calculateExperienceScore(candidate);
        double totalScore = scoringPolicy.calculateTotalScore(skillScore, experienceScore, aiResult.getScore());
        assert totalScore >= 0.0 && totalScore <= 100.0
                : "Invariant violation: Total score out of [0, 100]: " + totalScore;

        ScreeningStatus status = scoringPolicy.classify(totalScore, aiResult.isFallback());
        ScreeningResult result = new ScreeningResult(
                candidate.getCandidateId(),
                candidate.getFullName(),
                skillScore,
                experienceScore,
                aiResult.getScore(),
                totalScore,
                status,
                aiResult.isFallback(),
                aiResult.getSummary(),
                Instant.now());

        auditLogger.record(candidate.getCandidateId(), AuditAction.SCREENING_COMPLETED, status.name(),
                "totalScore=" + totalScore + ", fallback=" + aiResult.isFallback());
        LOGGER.log(Level.INFO, "Completed screening for {0}: status={1}, totalScore={2}",
                new Object[]{candidate.getCandidateId(), status, totalScore});
        return result;
    }

    /**
     * Records a structured audit entry for a fail-fast rejection. The exception itself is
     * rethrown to the caller, which owns logging/handling it (avoids log-and-rethrow, java:S2139).
     */
    private void recordValidationRejection(String candidateId, String stage, String reason) {
        auditLogger.record(candidateId, AuditAction.VALIDATION_FAILED, "REJECTED", stage + ": " + reason);
    }
}
