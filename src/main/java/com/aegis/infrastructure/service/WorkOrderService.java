package com.aegis.infrastructure.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aegis.infrastructure.dto.WorkOrderCreateRequest;
import com.aegis.infrastructure.dto.WorkOrderResponse;
import com.aegis.infrastructure.exception.ResourceNotFoundException;
import com.aegis.infrastructure.model.AppUser;
import com.aegis.infrastructure.model.WorkOrder;
import com.aegis.infrastructure.model.Worker;
import com.aegis.infrastructure.repository.AppUserRepository;
import com.aegis.infrastructure.repository.WorkOrderRepository;
import com.aegis.infrastructure.repository.WorkerRepository;

@Service
public class WorkOrderService {
    private final WorkOrderRepository workOrderRepository;
    private final WorkerRepository workerRepository;
    private final AppUserRepository userRepository;
    private final ReportLifecycleService lifecycleService;

    public WorkOrderService(WorkOrderRepository workOrderRepository, WorkerRepository workerRepository,
            AppUserRepository userRepository, ReportLifecycleService lifecycleService) {
        this.workOrderRepository = workOrderRepository;
        this.workerRepository = workerRepository;
        this.userRepository = userRepository;
        this.lifecycleService = lifecycleService;
    }

    @Transactional
    public WorkOrderResponse assign(WorkOrderCreateRequest request, String actorEmail) {
        Worker worker = workerRepository.findById(request.workerId())
                .orElseThrow(() -> new ResourceNotFoundException("Worker " + request.workerId() + " was not found"));
        AppUser actor = userRepository.findByEmailIgnoreCase(actorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));

        // Report status/history and work order share this transaction; any failure rolls all three back.
        var report = lifecycleService.transitionToAssigned(request.reportId(), "Work order assigned", actorEmail);
        WorkOrder workOrder = workOrderRepository.saveAndFlush(new WorkOrder(report, worker, request.priority(),
                request.dueDate(), actor, LocalDateTime.now()));
        return toResponse(workOrder);
    }

    private WorkOrderResponse toResponse(WorkOrder order) {
        return new WorkOrderResponse(order.getId(), order.getReport().getId(), order.getWorker().getId(),
                order.getPriority(), order.getDueDate(), order.getAssignedBy().getId(), order.getAssignedAt());
    }
}
