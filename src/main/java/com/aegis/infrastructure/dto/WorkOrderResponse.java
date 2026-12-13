package com.aegis.infrastructure.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.aegis.infrastructure.model.WorkOrderPriority;

public record WorkOrderResponse(Long id, Long reportId, Long workerId, WorkOrderPriority priority,
        LocalDate dueDate, Long assignedByUserId, LocalDateTime assignedAt) {
}
