package com.aegis.infrastructure.model;

import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum ReportStatus {
    REPORTED("Reported", "reported"),
    UNDER_REVIEW("Under Review", "under_review"),
    ASSIGNED("Assigned", "assigned"),
    IN_PROGRESS("In Progress", "in_progress"),
    COMPLETED("Completed", "completed"),
    VERIFIED("Verified", "verified");

    private final String label;
    private final String databaseValue;

    ReportStatus(String label, String databaseValue) {
        this.label = label;
        this.databaseValue = databaseValue;
    }

    @JsonValue
    public String label() { return label; }

    @JsonCreator
    public static ReportStatus fromApi(String value) {
        if (value != null) {
            for (ReportStatus status : values()) {
                if (status.label.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)
                        || status.databaseValue.equalsIgnoreCase(value)) return status;
            }
        }
        throw new IllegalArgumentException("Unknown report status");
    }

    public String databaseValue() { return databaseValue; }

    public static ReportStatus fromDatabase(String value) { return fromApi(value); }
}
