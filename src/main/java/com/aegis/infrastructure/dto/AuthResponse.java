package com.aegis.infrastructure.dto;

import com.aegis.infrastructure.model.UserRole;

public record AuthResponse(Long userId, String email, UserRole role) {
}
