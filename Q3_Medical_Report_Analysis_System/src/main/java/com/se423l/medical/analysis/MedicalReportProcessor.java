package com.se423l.medical.analysis;

import com.se423l.medical.model.AnalysisResult;
import com.se423l.medical.model.MedicalReport;
import com.se423l.medical.model.ReportCategory;

/**
 * Strategy interface for category-specific medical report analyzers.
 * New report categories can be plugged in without modifying the orchestrator.
 */
public interface MedicalReportProcessor {
    ReportCategory getSupportedCategory();

    boolean canProcess(MedicalReport report);

    AnalysisResult process(MedicalReport report);
}
