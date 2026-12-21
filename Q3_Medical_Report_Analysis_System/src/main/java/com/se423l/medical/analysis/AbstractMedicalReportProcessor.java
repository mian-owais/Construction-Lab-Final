package com.se423l.medical.analysis;

import com.se423l.medical.model.AnalysisFinding;
import com.se423l.medical.model.AnalysisResult;
import com.se423l.medical.model.MedicalReport;
import com.se423l.medical.model.ReportCategory;
import com.se423l.medical.model.SeverityLevel;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Template-method base class capturing shared timing, thread attribution,
 * overall severity calculation, and immutable result assembly across all
 * medical report processors.
 */
public abstract class AbstractMedicalReportProcessor implements MedicalReportProcessor {

    @Override
    public boolean canProcess(MedicalReport report) {
        return report != null && report.getDeclaredCategory() == getSupportedCategory();
    }

    @Override
    public final AnalysisResult process(MedicalReport report) {
        if (report == null) {
            throw new IllegalArgumentException("Report must not be null.");
        }
        long startNanos = System.nanoTime();
        List<AnalysisFinding> findings = extractFindings(report);
        simulateModelInferenceLatency();
        SeverityLevel overall = computeOverallSeverity(findings);
        String summary = buildSummary(report, findings, overall);
        long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;

        return new AnalysisResult(
                report.getReportId(),
                report.getPatientId(),
                report.getSourceFileName(),
                getSupportedCategory(),
                overall,
                summary,
                findings,
                Thread.currentThread().getName(),
                Instant.now(),
                elapsedMillis);
    }

    protected abstract List<AnalysisFinding> extractFindings(MedicalReport report);

    protected abstract String buildSummary(
            MedicalReport report, List<AnalysisFinding> findings, SeverityLevel overallSeverity);

    protected SeverityLevel computeOverallSeverity(List<AnalysisFinding> findings) {
        SeverityLevel highest = SeverityLevel.NORMAL;
        for (AnalysisFinding finding : findings) {
            if (finding.getSeverity().ordinal() > highest.ordinal()) {
                highest = finding.getSeverity();
            }
        }
        return highest;
    }

    private static final java.util.regex.Pattern LEADING_NUMBER =
            java.util.regex.Pattern.compile("^\\s*(-?\\d+(?:\\.\\d+)?)");

    protected Optional<Double> parseNumericField(MedicalReport report, String key) {
        String raw = report.getExtractedFields().get(key);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        java.util.regex.Matcher matcher = LEADING_NUMBER.matcher(raw);
        if (!matcher.find()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Double.parseDouble(matcher.group(1)));
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    /**
     * Checks whether a clinical keyword appears without an immediate negation prefix
     * (e.g. "no pleural effusion", "no evidence of dysplasia").
     */
    protected boolean containsPositiveTerm(String lowerText, String term) {
        int index = lowerText.indexOf(term);
        while (index >= 0) {
            String prefix = lowerText.substring(Math.max(0, index - 24), index);
            boolean negated = prefix.contains("no ") || prefix.contains("no evidence of ")
                    || prefix.contains("without ") || prefix.contains("negative for ");
            if (!negated) {
                return true;
            }
            index = lowerText.indexOf(term, index + term.length());
        }
        return false;
    }

    /**
     * Simulates lightweight inference workload so concurrent thread interleaving
     * is clearly observable during demonstration runs.
     */
    private void simulateModelInferenceLatency() {
        try {
            Thread.sleep(150L);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Report analysis interrupted for thread "
                    + Thread.currentThread().getName(), ex);
        }
    }
}
