package com.aegis.infrastructure.dto;

public record DashboardSummaryResponse(long openReports, long overdueReports, long unassignedReports,
        Double averageResponseSeconds, Double averageResolutionSeconds) {
}
