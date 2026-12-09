package com.aegis.infrastructure.controller;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Temporary authorization example. GET /api/protected/{role} — authenticated
 * role-specific access; no body; returns {"message":"...","role":"..."}.
 */
@RestController
public class RoleProtectedStubController {

    @GetMapping("/api/protected/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> admin(Authentication authentication) { return response(authentication); }

    @GetMapping("/api/protected/officer")
    @PreAuthorize("hasRole('OFFICER')")
    public Map<String, String> officer(Authentication authentication) { return response(authentication); }

    @GetMapping("/api/protected/citizen")
    @PreAuthorize("hasRole('CITIZEN')")
    public Map<String, String> citizen(Authentication authentication) { return response(authentication); }

    @GetMapping("/api/protected/supervisor")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public Map<String, String> supervisor(Authentication authentication) { return response(authentication); }

    @GetMapping("/api/protected/worker")
    @PreAuthorize("hasRole('WORKER')")
    public Map<String, String> worker(Authentication authentication) { return response(authentication); }

    private Map<String, String> response(Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next().getAuthority().substring("ROLE_".length());
        return Map.of("message", "Protected endpoint access granted", "role", role);
    }
}
