package com.aegis.infrastructure.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.aegis.infrastructure.dto.AssetRequest;
import com.aegis.infrastructure.dto.AssetResponse;
import com.aegis.infrastructure.service.AssetService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

/**
 * Asset CRUD API. Role policy is intentionally pending owner confirmation.
 */
@RestController
@RequestMapping("/api/assets")
@Validated
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) { this.assetService = assetService; }

    /** GET /api/assets — roles pending confirmation; no body; returns AssetResponse[]. */
    @GetMapping
    public List<AssetResponse> findAll() { return assetService.findAll(); }

    /** GET /api/assets/{id} — roles pending confirmation; no body; returns AssetResponse. */
    @GetMapping("/{id}")
    public AssetResponse findById(@PathVariable @Positive Long id) { return assetService.findById(id); }

    /** POST /api/assets — roles pending confirmation; AssetRequest JSON; returns AssetResponse (201). */
    @PostMapping
    public ResponseEntity<AssetResponse> create(@Valid @RequestBody AssetRequest request) {
        AssetResponse created = assetService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** PUT /api/assets/{id} — roles pending confirmation; full AssetRequest JSON; returns AssetResponse. */
    @PutMapping("/{id}")
    public AssetResponse update(@PathVariable @Positive Long id, @Valid @RequestBody AssetRequest request) {
        return assetService.update(id, request);
    }

    /** DELETE /api/assets/{id} — roles pending confirmation; no body; returns 204. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        assetService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
