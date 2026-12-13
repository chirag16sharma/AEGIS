package com.aegis.infrastructure.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import com.aegis.infrastructure.dto.AuthResponse;
import com.aegis.infrastructure.dto.CreateUserRequest;
import com.aegis.infrastructure.dto.LoginRequest;
import com.aegis.infrastructure.dto.RegisterRequest;
import com.aegis.infrastructure.exception.EmailAlreadyRegisteredException;
import com.aegis.infrastructure.model.AppUser;
import com.aegis.infrastructure.model.UserRole;
import com.aegis.infrastructure.repository.AppUserRepository;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager, AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse registerCitizen(RegisterRequest request) {
        return createUser(request.name(), request.email(), request.password(), UserRole.CITIZEN);
    }

    @Transactional
    public AuthResponse provisionUser(CreateUserRequest request) {
        return createUser(request.name(), request.email(), request.password(), request.role());
    }

    private AuthResponse createUser(String name, String submittedEmail, String password, UserRole role) {
        String email = submittedEmail.trim().toLowerCase(java.util.Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        AppUser user = new AppUser(name.trim(), email, passwordEncoder.encode(password), role);
        try {
            return toResponse(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            // Also covers concurrent registration requests racing on the database unique constraint.
            throw new EmailAlreadyRegisteredException();
        }
    }

    public AuthenticatedUser authenticate(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email().trim(), request.password()));
        AppUser user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user was not found"));
        return new AuthenticatedUser(toResponse(user), authentication);
    }

    private AuthResponse toResponse(AppUser user) {
        return new AuthResponse(user.getId(), user.getEmail(), user.getRole());
    }

    public record AuthenticatedUser(AuthResponse response, org.springframework.security.core.Authentication authentication) {}
}
