package com.aegis.infrastructure.dto;

import java.math.BigDecimal;
import com.aegis.infrastructure.model.ReportStatus;

public record ReportMapResponse(Long id, String title, ReportStatus status, String category,
        BigDecimal latitude, BigDecimal longitude) {
}
