package com.aegis.infrastructure.dto;

import com.aegis.infrastructure.model.AssetCategory;
import com.aegis.infrastructure.model.AssetCondition;
import java.math.BigDecimal;

/** Controlled asset response DTO. */
public record AssetResponse(Long id, String name, String zone, String location, AssetCategory category,
        BigDecimal latitude, BigDecimal longitude, AssetCondition condition, String photoUrl) {
}
