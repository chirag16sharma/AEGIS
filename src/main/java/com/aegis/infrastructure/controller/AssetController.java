package com.aegis.infrastructure.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.aegis.infrastructure.dto.AssetRequest;
import com.aegis.infrastructure.dto.AssetResponse;
import com.aegis.infrastructure.service.AssetService;
import com.aegis.infrastructure.model.AssetCategory;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

/**
 * Asset CRUD API with endpoint role authorization.
 */
@RestController
@RequestMapping("/api/assets")
@Validated
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) { this.assetService = assetService; }

    /** GET /api/assets — all five roles; no body; returns AssetResponse[]. */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER','CITIZEN','SUPERVISOR','WORKER')")
    public List<AssetResponse> findAll(@RequestParam(required = false) AssetCategory category) {
        return category == null ? assetService.findAll() : assetService.findByCategory(category);
    }

    /** GET /api/assets/{id} — all five roles; no body; returns AssetResponse. */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER','CITIZEN','SUPERVISOR','WORKER')")
    public AssetResponse findById(@PathVariable @Positive Long id) { return assetService.findById(id); }

    /** POST /api/assets — CITIZEN or OFFICER; AssetRequest JSON; returns AssetResponse (201). */
    @PostMapping
    @PreAuthorize("hasAnyRole('CITIZEN','OFFICER')")
    public ResponseEntity<AssetResponse> create(@Valid @RequestBody AssetRequest request) {
        AssetResponse created = assetService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** PUT /api/assets/{id} — OFFICER or SUPERVISOR; full AssetRequest JSON; returns AssetResponse. */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OFFICER','SUPERVISOR')")
    public AssetResponse update(@PathVariable @Positive Long id, @Valid @RequestBody AssetRequest request) {
        return assetService.update(id, request);
    }

    /** DELETE /api/assets/{id} — ADMIN; no body; returns 204. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        assetService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
