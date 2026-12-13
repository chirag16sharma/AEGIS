package com.aegis.infrastructure.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.aegis.infrastructure.dto.WorkOrderCreateRequest;
import com.aegis.infrastructure.dto.WorkOrderResponse;
import com.aegis.infrastructure.model.AppUser;
import com.aegis.infrastructure.model.Report;
import com.aegis.infrastructure.model.UserRole;
import com.aegis.infrastructure.model.WorkOrder;
import com.aegis.infrastructure.model.WorkOrderPriority;
import com.aegis.infrastructure.model.Worker;
import com.aegis.infrastructure.repository.AppUserRepository;
import com.aegis.infrastructure.repository.WorkOrderRepository;
import com.aegis.infrastructure.repository.WorkerRepository;

class WorkOrderServiceTest {
    @Test
    void createsWorkOrderAndRequestsAtomicAssignmentTransition() {
        WorkOrderRepository workOrders = mock(WorkOrderRepository.class);
        WorkerRepository workers = mock(WorkerRepository.class);
        AppUserRepository users = mock(AppUserRepository.class);
        ReportLifecycleService lifecycle = mock(ReportLifecycleService.class);
        Worker worker = mock(Worker.class);
        Report report = mock(Report.class);
        AppUser officer = new AppUser("Officer", "officer@aegis.com", "hash", UserRole.OFFICER);
        ReflectionTestUtils.setField(officer, "userId", 2L);
        when(worker.getId()).thenReturn(7L);
        when(report.getId()).thenReturn(12L);
        when(workers.findById(7L)).thenReturn(java.util.Optional.of(worker));
        when(users.findByEmailIgnoreCase(officer.getEmail())).thenReturn(java.util.Optional.of(officer));
        when(lifecycle.transitionToAssigned(12L, "Work order assigned", officer.getEmail())).thenReturn(report);
        when(workOrders.saveAndFlush(any(WorkOrder.class))).thenAnswer(invocation -> {
            WorkOrder saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 90L);
            return saved;
        });

        LocalDate dueDate = LocalDate.now().plusDays(3);
        WorkOrderService service = new WorkOrderService(workOrders, workers, users, lifecycle);
        WorkOrderResponse response = service.assign(
                new WorkOrderCreateRequest(12L, 7L, WorkOrderPriority.HIGH, dueDate), officer.getEmail());

        assertEquals(90L, response.id());
        assertEquals(12L, response.reportId());
        assertEquals(7L, response.workerId());
        assertEquals(WorkOrderPriority.HIGH, response.priority());
        assertEquals(dueDate, response.dueDate());
        assertEquals(2L, response.assignedByUserId());
        verify(lifecycle).transitionToAssigned(12L, "Work order assigned", officer.getEmail());
        verify(workOrders).saveAndFlush(any(WorkOrder.class));
    }
}
