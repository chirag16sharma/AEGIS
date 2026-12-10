package com.aegis.infrastructure.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.aegis.infrastructure.dto.AuthResponse;
import com.aegis.infrastructure.dto.LoginRequest;
import com.aegis.infrastructure.model.AppUser;
import com.aegis.infrastructure.repository.AppUserRepository;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;

    public AuthService(AuthenticationManager authenticationManager, AppUserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    public AuthenticatedUser authenticate(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        AppUser user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user was not found"));
        return new AuthenticatedUser(new AuthResponse(user.getId(), user.getEmail(), user.getRole()), authentication);
    }

    public record AuthenticatedUser(AuthResponse response, org.springframework.security.core.Authentication authentication) {}
}
