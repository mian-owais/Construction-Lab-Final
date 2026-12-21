package com.se423l.medical.analysis;

import com.se423l.medical.model.AnalysisFinding;
import com.se423l.medical.model.MedicalReport;
import com.se423l.medical.model.ReportCategory;
import com.se423l.medical.model.SeverityLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Analyzes histopathology and biopsy reports for specimen malignancy indicators.
 */
public class PathologyReportProcessor extends AbstractMedicalReportProcessor {

    @Override
    public ReportCategory getSupportedCategory() {
        return ReportCategory.PATHOLOGY;
    }

    @Override
    protected List<AnalysisFinding> extractFindings(MedicalReport report) {
        List<AnalysisFinding> findings = new ArrayList<>();
        String specimen = report.getExtractedFields().getOrDefault("specimen", "Unspecified specimen");
        String diagnosis = report.getExtractedFields().getOrDefault("diagnosis", report.getRawContent());
        String lower = diagnosis.toLowerCase(Locale.ROOT);

        findings.add(new AnalysisFinding("Specimen", specimen, SeverityLevel.NORMAL));

        if (containsPositiveTerm(lower, "malignant")
                || containsPositiveTerm(lower, "carcinoma")
                || containsPositiveTerm(lower, "high-grade")) {
            findings.add(new AnalysisFinding("Pathology Classification", diagnosis, SeverityLevel.CRITICAL));
        } else if (containsPositiveTerm(lower, "atypia")
                || containsPositiveTerm(lower, "dysplasia")
                || containsPositiveTerm(lower, "borderline")
                || containsPositiveTerm(lower, "inflammation")) {
            findings.add(new AnalysisFinding("Pathology Classification", diagnosis, SeverityLevel.WARNING));
        } else {
            findings.add(new AnalysisFinding("Pathology Classification", diagnosis, SeverityLevel.NORMAL));
        }
        return findings;
    }

    @Override
    protected String buildSummary(
            MedicalReport report, List<AnalysisFinding> findings, SeverityLevel overallSeverity) {
        String specimen = report.getExtractedFields().getOrDefault("specimen", "Specimen");
        return String.format("Pathology report (%s, %s) classified; highest severity=%s.",
                specimen, report.getFormat(), overallSeverity);
    }
}
