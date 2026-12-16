package com.aegis.infrastructure.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.aegis.infrastructure.model.ReportStatus;
import com.aegis.infrastructure.model.WorkOrderPriority;

public record ReportResponse(Long id, String title, String location, String description, String category,
        BigDecimal latitude, BigDecimal longitude, ReportStatus status, WorkOrderPriority priority,
        String photoUrl, LocalDateTime createdAt) {
}
