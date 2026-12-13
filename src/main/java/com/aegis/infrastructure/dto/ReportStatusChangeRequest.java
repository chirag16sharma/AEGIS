package com.aegis.infrastructure.dto;

import com.aegis.infrastructure.model.ReportStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportStatusChangeRequest(@NotNull ReportStatus toStatus, @Size(max = 2000) String notes) {
}
