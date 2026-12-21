package com.se423l.medical.model;

/**
 * Supported clinical report categories.
 * New categories can be added by extending this enum and registering a
 * matching {@link com.se423l.medical.analysis.MedicalReportProcessor}.
 */
public enum ReportCategory {
    BLOOD_TEST("Blood Test"),
    RADIOLOGY("Radiology Report"),
    PATHOLOGY("Pathology Report"),
    UNKNOWN("Unclassified Report");

    private final String displayName;

    ReportCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
