package com.aegis.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aegis.infrastructure.model.Worker;

public interface WorkerRepository extends JpaRepository<Worker, Long> {
}
