package com.se423l.resume.legacy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REFERENCE BASELINE ONLY (NOT COMPILED IN MAVEN src/main/java).
 *
 * Because no legacy source file was supplied in the workspace, this class
 * models the problematic pre-refactoring implementation described in Q2:
 *   1. Long Method / God Class (parsing, validation, AI call, scoring, storage, printing)
 *   2. Duplicated Code (repeated format checks and skill-matching loops)
 *   3. Feature Envy / Tight Coupling (direct instantiation of concrete AI client, raw maps)
 *   4. Poor Encapsulation (public mutable fields, exposed internal list, magic numbers)
 *   5. Swallowed Exceptions & Weak Error Handling (catch-all returning magic -1/0)
 *
 * The SonarQube findings below are the smells this baseline exists to demonstrate
 * (see docs/REFACTORING_REPORT.md and docs/CODE_QUALITY_REPORT.md), so they are
 * intentionally suppressed here rather than "fixed":
 *   java:S106  - System.out instead of a logger
 *   java:S4507 - printStackTrace() debug output
 *   java:S3358 - nested ternary for status classification
 *   java:S112  - generic RuntimeException from the AI client
 */
@SuppressWarnings({"java:S106", "java:S4507", "java:S3358", "java:S112"})
public class LegacyResumeScreener {
    public List<Map<String, Object>> history = new ArrayList<>();
    public String lastError = "";
    private final SimpleAiClient ai = new SimpleAiClient();

    public double screenResume(String name, String email, int years, String fileName, String content,
                               List<String> requiredSkills) {
        // Smell: Weak inline validation; returns magic number -1 instead of failing fast.
        if (fileName == null || content == null) {
            lastError = "bad input";
            return -1;
        }
        // Smell: Duplicated extension checking (also repeated in batchScreen below).
        if (!fileName.endsWith(".txt") && !fileName.endsWith(".pdf") && !fileName.endsWith(".docx")) {
            System.out.println("Unsupported file");
            return -1;
        }

        // Smell: Parsing, scoring, AI evaluation, persistence, and I/O all inside one method.
        String lower = content.toLowerCase();
        int matched = 0;
        for (String s : requiredSkills) {
            if (lower.contains(s.toLowerCase())) {
                matched++;
            }
        }
        double skillScore = requiredSkills.isEmpty() ? 0 : ((double) matched / requiredSkills.size()) * 100.0;
        double expScore = Math.min(years * 10.0, 100.0); // Magic numbers

        double aiScore;
        try {
            aiScore = ai.callRemoteAi(content);
        } catch (Exception e) {
            // Smell: Swallowed exception, no structured logging, no retry or fallback audit record.
            e.printStackTrace();
            return 0;
        }

        double total = (skillScore * 0.5) + (expScore * 0.2) + (aiScore * 0.3); // Magic weights
        String status = total >= 70 ? "SHORTLISTED" : (total >= 50 ? "REVIEW" : "REJECTED");

        Map<String, Object> row = new HashMap<>();
        row.put("name", name);
        row.put("email", email);
        row.put("score", total);
        row.put("status", status);
        history.add(row);
        System.out.println(name + " => " + status + " (" + total + ")");
        return total;
    }

    public List<Double> batchScreen(List<String> files, List<String> contents, List<String> requiredSkills) {
        List<Double> scores = new ArrayList<>();
        for (int i = 0; i < files.size(); i++) {
            String fileName = files.get(i);
            // Smell: Duplicated extension check copy-pasted from screenResume().
            if (!fileName.endsWith(".txt") && !fileName.endsWith(".pdf") && !fileName.endsWith(".docx")) {
                scores.add(-1.0);
                continue;
            }
            // Smell: Duplicated skill matching loop copy-pasted from screenResume().
            int matched = 0;
            String lower = contents.get(i).toLowerCase();
            for (String s : requiredSkills) {
                if (lower.contains(s.toLowerCase())) {
                    matched++;
                }
            }
            double skillScore = requiredSkills.isEmpty() ? 0 : ((double) matched / requiredSkills.size()) * 100.0;
            scores.add(skillScore);
        }
        return scores;
    }

    private static class SimpleAiClient {
        double callRemoteAi(String text) {
            if (text.contains("FAIL_AI")) {
                throw new RuntimeException("AI service timeout");
            }
            return text.length() > 80 ? 85.0 : 55.0;
        }
    }
}
