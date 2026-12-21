package com.se423l.medical.analysis;

import com.se423l.medical.model.AnalysisFinding;
import com.se423l.medical.model.MedicalReport;
import com.se423l.medical.model.ReportCategory;
import com.se423l.medical.model.SeverityLevel;
import java.util.ArrayList;
import java.util.List;

/**
 * Analyzes hematology / blood chemistry reports against reference intervals.
 */
public class BloodTestReportProcessor extends AbstractMedicalReportProcessor {

    @Override
    public ReportCategory getSupportedCategory() {
        return ReportCategory.BLOOD_TEST;
    }

    @Override
    protected List<AnalysisFinding> extractFindings(MedicalReport report) {
        List<AnalysisFinding> findings = new ArrayList<>();

        parseNumericField(report, "hemoglobin").ifPresent(hb -> {
            if (hb < 10.0) {
                findings.add(new AnalysisFinding("Hemoglobin", hb + " g/dL (severely low)", SeverityLevel.CRITICAL));
            } else if (hb < 12.0 || hb > 17.5) {
                findings.add(new AnalysisFinding("Hemoglobin", hb + " g/dL (outside 12.0-17.5)", SeverityLevel.WARNING));
            } else {
                findings.add(new AnalysisFinding("Hemoglobin", hb + " g/dL (within normal range)", SeverityLevel.NORMAL));
            }
        });

        parseNumericField(report, "wbc").ifPresent(wbc -> {
            if (wbc > 15.0 || wbc < 2.5) {
                findings.add(new AnalysisFinding("WBC Count", wbc + " x10^9/L (critical deviation)", SeverityLevel.CRITICAL));
            } else if (wbc > 11.0 || wbc < 4.0) {
                findings.add(new AnalysisFinding("WBC Count", wbc + " x10^9/L (outside 4.0-11.0)", SeverityLevel.WARNING));
            } else {
                findings.add(new AnalysisFinding("WBC Count", wbc + " x10^9/L (within normal range)", SeverityLevel.NORMAL));
            }
        });

        parseNumericField(report, "glucose").ifPresent(glucose -> {
            if (glucose >= 200.0 || glucose < 55.0) {
                findings.add(new AnalysisFinding("Fasting Glucose", glucose + " mg/dL (urgent review)", SeverityLevel.CRITICAL));
            } else if (glucose >= 126.0 || glucose < 70.0) {
                findings.add(new AnalysisFinding("Fasting Glucose", glucose + " mg/dL (abnormal)", SeverityLevel.WARNING));
            } else {
                findings.add(new AnalysisFinding("Fasting Glucose", glucose + " mg/dL (normal)", SeverityLevel.NORMAL));
            }
        });

        if (findings.isEmpty()) {
            findings.add(new AnalysisFinding("Blood Panel", "No numeric biomarkers detected; manual review advised", SeverityLevel.WARNING));
        }
        return findings;
    }

    @Override
    protected String buildSummary(
            MedicalReport report, List<AnalysisFinding> findings, SeverityLevel overallSeverity) {
        return String.format("Blood test (%s) yielded %d finding(s); highest severity=%s.",
                report.getFormat(), findings.size(), overallSeverity);
    }
}
