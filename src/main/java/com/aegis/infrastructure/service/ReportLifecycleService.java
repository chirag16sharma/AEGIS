package com.aegis.infrastructure.service;

import java.time.LocalDateTime;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aegis.infrastructure.dto.ReportStatusResponse;
import com.aegis.infrastructure.exception.InvalidStatusTransitionException;
import com.aegis.infrastructure.exception.ResourceNotFoundException;
import com.aegis.infrastructure.model.AppUser;
import com.aegis.infrastructure.model.Report;
import com.aegis.infrastructure.model.ReportStatus;
import com.aegis.infrastructure.model.StatusHistory;
import com.aegis.infrastructure.model.UserRole;
import com.aegis.infrastructure.repository.AppUserRepository;
import com.aegis.infrastructure.repository.ReportRepository;
import com.aegis.infrastructure.repository.StatusHistoryRepository;
import com.aegis.infrastructure.repository.WorkOrderRepository;

@Service
public class ReportLifecycleService {
    private final ReportRepository reportRepository;
    private final AppUserRepository userRepository;
    private final WorkOrderRepository workOrderRepository;
    private final StatusHistoryRepository historyRepository;
    private final ReportStatusStateMachine stateMachine;

    public ReportLifecycleService(ReportRepository reportRepository, AppUserRepository userRepository,
            WorkOrderRepository workOrderRepository, StatusHistoryRepository historyRepository,
            ReportStatusStateMachine stateMachine) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.workOrderRepository = workOrderRepository;
        this.historyRepository = historyRepository;
        this.stateMachine = stateMachine;
    }

    @Transactional
    public ReportStatusResponse transition(Long reportId, ReportStatus nextStatus, String notes, String actorEmail) {
        if (nextStatus == ReportStatus.ASSIGNED) {
            throw new InvalidStatusTransitionException("Assigned status requires creating a work order.");
        }
        AppUser actor = getUser(actorEmail);
        Report report = getReportForUpdate(reportId);
        ReportStatus from = report.getStatus();
        stateMachine.requireNext(from, nextStatus);
        authorize(actor, report, from, nextStatus);
        return transitionAndLog(report, actor, from, nextStatus, notes);
    }

    @Transactional
    public Report transitionToAssigned(Long reportId, String notes, String actorEmail) {
        AppUser actor = getUser(actorEmail);
        if (!hasRole(actor, UserRole.ADMIN, UserRole.OFFICER, UserRole.SUPERVISOR)) {
            throw new AccessDeniedException("Only ADMIN, OFFICER, or SUPERVISOR may assign reports");
        }
        Report report = getReportForUpdate(reportId);
        ReportStatus from = report.getStatus();
        stateMachine.requireNext(from, ReportStatus.ASSIGNED);
        transitionAndLog(report, actor, from, ReportStatus.ASSIGNED, notes);
        return report;
    }

    private ReportStatusResponse transitionAndLog(Report report, AppUser actor, ReportStatus from,
            ReportStatus to, String notes) {
        report.transitionTo(to);
        reportRepository.save(report);
        StatusHistory history = historyRepository.save(new StatusHistory(report, from, to, actor,
                LocalDateTime.now(), blankToNull(notes)));
        return new ReportStatusResponse(report.getId(), from, to, history.getId(), history.getUpdatedAt());
    }

    private void authorize(AppUser actor, Report report, ReportStatus from, ReportStatus to) {
        if (to == ReportStatus.UNDER_REVIEW) {
            requireRole(actor, "ADMIN", UserRole.ADMIN, UserRole.OFFICER, UserRole.SUPERVISOR);
            return;
        }
        if (to == ReportStatus.IN_PROGRESS || to == ReportStatus.COMPLETED) {
            if (actor.getRole() != UserRole.WORKER) {
                throw new AccessDeniedException("Only assigned WORKER may change report to " + to.label());
            }
            var order = workOrderRepository.findTopByReport_IdOrderByAssignedAtDesc(report.getId())
                    .orElseThrow(() -> new AccessDeniedException("No worker is assigned to this report"));
            if (order.getWorker().getUser() == null
                    || !order.getWorker().getUser().getId().equals(actor.getId())) {
                throw new AccessDeniedException("Only the assigned WORKER may change this report");
            }
            return;
        }
        if (to == ReportStatus.VERIFIED) {
            requireRole(actor, "ADMIN or SUPERVISOR", UserRole.ADMIN, UserRole.SUPERVISOR);
            return;
        }
        throw new AccessDeniedException("Role may not perform this status transition");
    }

    private void requireRole(AppUser actor, String allowed, UserRole... roles) {
        if (!hasRole(actor, roles)) throw new AccessDeniedException("Only " + allowed + " may perform this transition");
    }

    private boolean hasRole(AppUser user, UserRole... roles) {
        for (UserRole role : roles) if (user.getRole() == role) return true;
        return false;
    }

    private Report getReportForUpdate(Long id) {
        return reportRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report " + id + " was not found"));
    }

    private AppUser getUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));
    }

    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }

}
