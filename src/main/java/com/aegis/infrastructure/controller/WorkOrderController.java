package com.aegis.infrastructure.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.aegis.infrastructure.dto.WorkOrderCreateRequest;
import com.aegis.infrastructure.dto.WorkOrderResponse;
import com.aegis.infrastructure.service.WorkOrderService;

import jakarta.validation.Valid;

/** POST /api/work-orders — ADMIN, OFFICER, SUPERVISOR assign worker, priority, and deadline. */
@RestController
@RequestMapping("/api/work-orders")
@Validated
public class WorkOrderController {
    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER','SUPERVISOR')")
    public ResponseEntity<WorkOrderResponse> assign(@Valid @RequestBody WorkOrderCreateRequest request,
            Authentication authentication) {
        WorkOrderResponse response = workOrderService.assign(request, authentication.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }
}
