package com.aegis.infrastructure.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aegis.infrastructure.model.AppUser;

/** PLACEHOLDER repository pending Dev B's finalized user repository design. */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
}
