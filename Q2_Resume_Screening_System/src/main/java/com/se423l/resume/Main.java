package com.se423l.resume;

import com.se423l.resume.ai.HeuristicAiEvaluator;
import com.se423l.resume.ai.ResilientAiEvaluator;
import com.se423l.resume.audit.InMemoryAuditTrail;
import com.se423l.resume.exception.ResumeScreeningException;
import com.se423l.resume.model.AuditEvent;
import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ResumeUpload;
import com.se423l.resume.model.ScreeningResult;
import com.se423l.resume.parser.DefaultResumeParser;
import com.se423l.resume.scoring.WeightedScoringPolicy;
import com.se423l.resume.service.ResumeScreeningService;
import com.se423l.resume.validation.CandidateValidator;
import com.se423l.resume.validation.ResumeValidator;
import java.util.List;

/**
 * Concise CLI demo showcasing refactored screening, fail-fast rejections,
 * fail-safe AI fallback, and structured audit trail output.
 */
public class Main {
    public static void main(String[] args) {
        InMemoryAuditTrail auditTrail = new InMemoryAuditTrail();
        ResumeScreeningService service = new ResumeScreeningService(
                new CandidateValidator(),
                new ResumeValidator(),
                new DefaultResumeParser(),
                new ResilientAiEvaluator(new HeuristicAiEvaluator(), auditTrail, 2),
                new WeightedScoringPolicy(),
                auditTrail);

        List<String> requiredSkills = List.of("Java", "Spring", "SQL", "Git");

        System.out.println("=================================================================");
        System.out.println("  AI-Based Resume Screening System (SE423L Q2 Demo)");
        System.out.println("=================================================================");

        runScenario(service, "1. Strong valid candidate",
                new CandidateInfo("C-101", "Ayesha Khan", "ayesha.khan@example.com", 5),
                new ResumeUpload("ayesha_resume.pdf",
                        "Education: BS Software Engineering. Experience: 5 years as Java developer "
                                + "working with Spring, SQL, Git, microservices, and CI/CD pipelines."),
                requiredSkills);

        runScenario(service, "2. Unsupported file format (fail-fast)",
                new CandidateInfo("C-102", "Bilal Ahmed", "bilal@example.com", 3),
                new ResumeUpload("bilal_resume.exe",
                        "Education: BS CS. Experience: Java developer with Spring and SQL."),
                requiredSkills);

        runScenario(service, "3. Incomplete resume missing Education (fail-fast)",
                new CandidateInfo("C-103", "Hira Tariq", "hira@example.com", 2),
                new ResumeUpload("hira_resume.txt",
                        "Experience: Junior developer skilled in Java, SQL, and Git."),
                requiredSkills);

        runScenario(service, "4. Transient/persistent AI outage (fail-safe fallback)",
                new CandidateInfo("C-104", "Omar Raza", "omar@example.com", 4),
                new ResumeUpload("omar_resume.docx",
                        "Education: BS Computer Science. Experience: Java engineer using Spring, SQL, Git. "
                                + "SIMULATE_AI_FAILURE marker."),
                requiredSkills);

        System.out.println("\n--- Audit Trail (" + auditTrail.getEvents().size() + " events) ---");
        for (AuditEvent event : auditTrail.getEvents()) {
            System.out.println("  " + event);
        }
        System.out.println("=================================================================");
    }

    private static void runScenario(
            ResumeScreeningService service,
            String label,
            CandidateInfo candidate,
            ResumeUpload upload,
            List<String> requiredSkills) {
        System.out.println("\n[" + label + "]");
        try {
            ScreeningResult result = service.screenCandidate(candidate, upload, requiredSkills);
            System.out.printf("  OUTCOME: %s | total=%.2f (skills=%.1f, exp=%.1f, ai=%.1f, fallback=%s)%n",
                    result.getStatus(), result.getTotalScore(), result.getSkillScore(),
                    result.getExperienceScore(), result.getAiScore(), result.isUsedAiFallback());
            System.out.println("  NOTE   : " + result.getRationale());
        } catch (ResumeScreeningException ex) {
            System.out.println("  REJECTED (" + ex.getClass().getSimpleName() + "): " + ex.getMessage());
        }
    }
}
