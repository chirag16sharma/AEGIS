package com.aegis.infrastructure.dto;

import com.aegis.infrastructure.model.AssetStatus;

/** Placeholder response DTO; align with the agreed Dev C/D API contract. */
public record AssetResponse(Long id, String name, String description, String location,
        AssetStatus status, Long version) {
}
