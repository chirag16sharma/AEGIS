package com.aegis.infrastructure.dto;

public record CsrfTokenResponse(String token, String headerName) {
}
