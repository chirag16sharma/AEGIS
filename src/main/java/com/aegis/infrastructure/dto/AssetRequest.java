package com.aegis.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.aegis.infrastructure.model.AssetCategory;
import com.aegis.infrastructure.model.AssetCondition;
import java.math.BigDecimal;

/** Validated request matching the lower-case assets schema and approved frontend mapping. */
public record AssetRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 100) String zone,
        @NotBlank @Size(max = 300) String location,
        @NotNull AssetCategory category,
        @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude,
        AssetCondition condition) {
}
