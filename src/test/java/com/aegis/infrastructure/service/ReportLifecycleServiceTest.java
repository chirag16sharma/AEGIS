package com.aegis.infrastructure.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import com.aegis.infrastructure.dto.ReportStatusResponse;
import com.aegis.infrastructure.exception.InvalidStatusTransitionException;
import com.aegis.infrastructure.model.AppUser;
import com.aegis.infrastructure.model.Report;
import com.aegis.infrastructure.model.ReportStatus;
import com.aegis.infrastructure.model.StatusHistory;
import com.aegis.infrastructure.model.UserRole;
import com.aegis.infrastructure.repository.AppUserRepository;
import com.aegis.infrastructure.repository.ReportRepository;
import com.aegis.infrastructure.repository.StatusHistoryRepository;
import com.aegis.infrastructure.repository.WorkOrderRepository;

import static org.mockito.Mockito.mock;
import org.mockito.ArgumentCaptor;

class ReportLifecycleServiceTest {
    private ReportRepository reports;
    private AppUserRepository users;
    private WorkOrderRepository workOrders;
    private StatusHistoryRepository histories;
    private ReportLifecycleService service;

    @BeforeEach
    void setup() {
        reports = mock(ReportRepository.class);
        users = mock(AppUserRepository.class);
        workOrders = mock(WorkOrderRepository.class);
        histories = mock(StatusHistoryRepository.class);
        when(histories.save(any(StatusHistory.class))).thenAnswer(call -> call.getArgument(0));
        service = new ReportLifecycleService(reports, users, workOrders, histories,
                new ReportStatusStateMachine());
    }

    @Test
    void validTransitionUpdatesReportAndWritesFromToActorAndTimestamp() {
        AppUser officer = user("officer@aegis.com", UserRole.OFFICER, 2L);
        Report report = report(ReportStatus.REPORTED, 40L);
        when(users.findByEmailIgnoreCase(officer.getEmail())).thenReturn(Optional.of(officer));
        when(reports.findByIdForUpdate(40L)).thenReturn(Optional.of(report));

        ReportStatusResponse response = service.transition(40L, ReportStatus.UNDER_REVIEW,
                "Initial review", officer.getEmail());

        assertEquals(ReportStatus.UNDER_REVIEW, report.getStatus());
        assertEquals(ReportStatus.REPORTED, response.fromStatus());
        assertEquals(ReportStatus.UNDER_REVIEW, response.toStatus());
        ArgumentCaptor<StatusHistory> historyCaptor = ArgumentCaptor.forClass(StatusHistory.class);
        verify(histories).save(historyCaptor.capture());
        StatusHistory history = historyCaptor.getValue();
        assertEquals(ReportStatus.REPORTED, history.getFromStatus());
        assertEquals(ReportStatus.UNDER_REVIEW, history.getToStatus());
        assertEquals(officer, history.getUpdatedBy());
        assertEquals("Initial review", history.getNotes());
        verify(reports).save(report);
    }

    @Test
    void invalidSkipLeavesReportAndHistoryUntouched() {
        AppUser officer = user("officer@aegis.com", UserRole.OFFICER, 2L);
        Report report = report(ReportStatus.REPORTED, 41L);
        when(users.findByEmailIgnoreCase(officer.getEmail())).thenReturn(Optional.of(officer));
        when(reports.findByIdForUpdate(41L)).thenReturn(Optional.of(report));

        assertThrows(InvalidStatusTransitionException.class,
                () -> service.transition(41L, ReportStatus.ASSIGNED, null, officer.getEmail()));

        assertEquals(ReportStatus.REPORTED, report.getStatus());
        verify(reports, never()).save(any(Report.class));
        verify(histories, never()).save(any(StatusHistory.class));
    }

    @Test
    void citizenCannotForceReviewTransition() {
        AppUser citizen = user("citizen@aegis.com", UserRole.CITIZEN, 3L);
        Report report = report(ReportStatus.REPORTED, 42L);
        when(users.findByEmailIgnoreCase(citizen.getEmail())).thenReturn(Optional.of(citizen));
        when(reports.findByIdForUpdate(42L)).thenReturn(Optional.of(report));

        assertThrows(AccessDeniedException.class,
                () -> service.transition(42L, ReportStatus.UNDER_REVIEW, null, citizen.getEmail()));

        verify(reports, never()).save(any(Report.class));
        verify(histories, never()).save(any(StatusHistory.class));
    }

    @Test
    void workerMustOwnLatestAssignmentToAdvanceWork() {
        AppUser worker = user("worker@aegis.com", UserRole.WORKER, 5L);
        Report report = report(ReportStatus.ASSIGNED, 43L);
        when(users.findByEmailIgnoreCase(worker.getEmail())).thenReturn(Optional.of(worker));
        when(reports.findByIdForUpdate(43L)).thenReturn(Optional.of(report));

        assertThrows(AccessDeniedException.class,
                () -> service.transition(43L, ReportStatus.IN_PROGRESS, null, worker.getEmail()));

        verify(reports, never()).save(any(Report.class));
        verify(histories, never()).save(any(StatusHistory.class));
    }

    private AppUser user(String email, UserRole role, Long id) {
        AppUser user = new AppUser(role.name(), email, "hash", role);
        ReflectionTestUtils.setField(user, "userId", id);
        return user;
    }

    private Report report(ReportStatus status, Long id) {
        Report report = new Report("Test", "Here", null, "Road", BigDecimal.ZERO, BigDecimal.ZERO,
                null, status, null, LocalDateTime.now());
        ReflectionTestUtils.setField(report, "id", id);
        return report;
    }
}
