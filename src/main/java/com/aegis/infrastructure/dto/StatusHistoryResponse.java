package com.aegis.infrastructure.dto;

import java.time.LocalDateTime;

import com.aegis.infrastructure.model.ReportStatus;

public record StatusHistoryResponse(Long id, Long reportId, ReportStatus fromStatus, ReportStatus toStatus,
        Long updatedByUserId, String updatedByEmail, LocalDateTime changedAt, String notes) {
}
