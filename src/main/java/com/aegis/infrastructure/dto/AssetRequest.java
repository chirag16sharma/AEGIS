package com.aegis.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Placeholder CRUD payload; field names and limits require Dev B confirmation. */
public record AssetRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 2000) String description,
        @NotBlank @Size(max = 300) String location) {
}
