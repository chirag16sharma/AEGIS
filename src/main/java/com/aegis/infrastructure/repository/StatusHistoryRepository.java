package com.aegis.infrastructure.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aegis.infrastructure.model.StatusHistory;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByReport_IdOrderByUpdatedAtAscIdAsc(Long reportId);
}
