package com.aegis.infrastructure.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aegis.infrastructure.model.WorkOrder;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {
    Optional<WorkOrder> findTopByReport_IdOrderByAssignedAtDesc(Long reportId);
}
