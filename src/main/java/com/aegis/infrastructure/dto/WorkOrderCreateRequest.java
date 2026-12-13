package com.aegis.infrastructure.dto;

import java.time.LocalDate;

import com.aegis.infrastructure.model.WorkOrderPriority;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WorkOrderCreateRequest(
        @NotNull @Positive Long reportId,
        @NotNull @Positive Long workerId,
        @NotNull WorkOrderPriority priority,
        @NotNull @FutureOrPresent LocalDate dueDate) {
}
