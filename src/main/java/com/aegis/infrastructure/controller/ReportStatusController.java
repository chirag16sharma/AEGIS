package com.aegis.infrastructure.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aegis.infrastructure.dto.ReportStatusChangeRequest;
import com.aegis.infrastructure.dto.ReportStatusResponse;
import com.aegis.infrastructure.dto.StatusHistoryResponse;
import com.aegis.infrastructure.service.ReportLifecycleService;
import com.aegis.infrastructure.service.StatusHistoryService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/reports")
@Validated
public class ReportStatusController {
    private final ReportLifecycleService lifecycleService;
    private final StatusHistoryService historyService;

    public ReportStatusController(ReportLifecycleService lifecycleService, StatusHistoryService historyService) {
        this.lifecycleService = lifecycleService;
        this.historyService = historyService;
    }

    /** PATCH /api/reports/{id}/status — authorized ADMIN/OFFICER/SUPERVISOR/assigned WORKER transition. */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER','SUPERVISOR','WORKER')")
    public ReportStatusResponse transition(@PathVariable @Positive Long id,
            @Valid @RequestBody ReportStatusChangeRequest request, Authentication authentication) {
        return lifecycleService.transition(id, request.toStatus(), request.notes(), authentication.getName());
    }

    /** GET /api/reports/{id}/status-history — any authenticated role; ordered change log. */
    @GetMapping("/{id}/status-history")
    public List<StatusHistoryResponse> history(@PathVariable @Positive Long id) {
        return historyService.findForReport(id);
    }
}
