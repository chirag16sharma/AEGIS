package com.aegis.infrastructure.dto;

import java.time.LocalDateTime;

import com.aegis.infrastructure.model.ReportStatus;

public record ReportStatusResponse(Long reportId, ReportStatus fromStatus, ReportStatus toStatus,
        Long historyId, LocalDateTime changedAt) {
}
