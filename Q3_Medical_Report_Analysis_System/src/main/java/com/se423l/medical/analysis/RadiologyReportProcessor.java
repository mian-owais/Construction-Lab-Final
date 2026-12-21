package com.se423l.medical.analysis;

import com.se423l.medical.model.AnalysisFinding;
import com.se423l.medical.model.MedicalReport;
import com.se423l.medical.model.ReportCategory;
import com.se423l.medical.model.SeverityLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Analyzes diagnostic imaging reports (X-Ray, CT, MRI) for critical radiological terms.
 */
public class RadiologyReportProcessor extends AbstractMedicalReportProcessor {

    @Override
    public ReportCategory getSupportedCategory() {
        return ReportCategory.RADIOLOGY;
    }

    @Override
    protected List<AnalysisFinding> extractFindings(MedicalReport report) {
        List<AnalysisFinding> findings = new ArrayList<>();
        String modality = report.getExtractedFields().getOrDefault("modality", "Unspecified imaging");
        String impression = report.getExtractedFields().getOrDefault("impression", report.getRawContent());
        String lower = impression.toLowerCase(Locale.ROOT);

        findings.add(new AnalysisFinding("Modality", modality, SeverityLevel.NORMAL));

        if (containsPositiveTerm(lower, "hemorrhage")
                || containsPositiveTerm(lower, "pneumothorax")
                || containsPositiveTerm(lower, "acute fracture")) {
            findings.add(new AnalysisFinding("Acute Finding", impression, SeverityLevel.CRITICAL));
        } else if (containsPositiveTerm(lower, "nodule")
                || containsPositiveTerm(lower, "opacity")
                || containsPositiveTerm(lower, "effusion")
                || containsPositiveTerm(lower, "follow-up")) {
            findings.add(new AnalysisFinding("Follow-Up Finding", impression, SeverityLevel.WARNING));
        } else {
            findings.add(new AnalysisFinding("Impression", impression, SeverityLevel.NORMAL));
        }
        return findings;
    }

    @Override
    protected String buildSummary(
            MedicalReport report, List<AnalysisFinding> findings, SeverityLevel overallSeverity) {
        String modality = report.getExtractedFields().getOrDefault("modality", "Imaging");
        return String.format("Radiology report (%s, %s) evaluated; highest severity=%s.",
                modality, report.getFormat(), overallSeverity);
    }
}
