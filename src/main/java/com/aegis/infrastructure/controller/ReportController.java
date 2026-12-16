package com.aegis.infrastructure.controller;

import java.net.URI;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.aegis.infrastructure.dto.ReportCreateRequest;
import com.aegis.infrastructure.dto.ReportResponse;
import com.aegis.infrastructure.service.ReportService;
import com.aegis.infrastructure.model.ReportStatus;
import com.aegis.infrastructure.model.WorkOrderPriority;
import com.aegis.infrastructure.dto.ReportMapResponse;
import java.util.List;

import jakarta.validation.Valid;

/** POST /api/reports — authenticated; multipart form; creates a report and returns its DTO. */
@RestController
@RequestMapping("/api/reports")
@Validated
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public List<ReportResponse> search(@RequestParam(required = false) ReportStatus status,
            @RequestParam(required = false) WorkOrderPriority priority,
            @RequestParam(required = false) String category) {
        return reportService.search(status, priority, category);
    }

    @GetMapping("/map")
    public List<ReportMapResponse> mapReports() { return reportService.mapReports(); }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReportResponse> create(@Valid @ModelAttribute ReportCreateRequest request,
            Authentication authentication) {
        ReportResponse created = reportService.create(request, authentication.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }
}
