package com.aegis.infrastructure.controller;

import java.net.URI;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.aegis.infrastructure.dto.ReportCreateRequest;
import com.aegis.infrastructure.dto.ReportResponse;
import com.aegis.infrastructure.service.ReportService;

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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReportResponse> create(@Valid @ModelAttribute ReportCreateRequest request,
            Authentication authentication) {
        ReportResponse created = reportService.create(request, authentication.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }
}
