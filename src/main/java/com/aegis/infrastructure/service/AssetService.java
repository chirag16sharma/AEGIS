package com.aegis.infrastructure.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aegis.infrastructure.dto.AssetRequest;
import com.aegis.infrastructure.dto.AssetResponse;
import com.aegis.infrastructure.exception.ResourceNotFoundException;
import com.aegis.infrastructure.model.Asset;
import com.aegis.infrastructure.model.AssetCategory;
import com.aegis.infrastructure.repository.AssetRepository;

@Service
@Transactional(readOnly = true)
public class AssetService {

    private final AssetRepository assetRepository;

    public AssetService(AssetRepository assetRepository) { this.assetRepository = assetRepository; }

    public List<AssetResponse> findAll() {
        return assetRepository.findAll().stream().map(AssetService::toResponse).toList();
    }

    public List<AssetResponse> findByCategory(AssetCategory category) {
        return assetRepository.findByCategoryOrderByIdAsc(category).stream().map(AssetService::toResponse).toList();
    }

    public AssetResponse findById(Long id) {
        return toResponse(getAsset(id));
    }

    @Transactional
    public AssetResponse create(AssetRequest request) {
        Asset asset = new Asset(request.name(), request.zone(), request.location(), request.category(),
                request.latitude(), request.longitude(), request.condition());
        return toResponse(assetRepository.save(asset));
    }

    @Transactional
    public AssetResponse update(Long id, AssetRequest request) {
        Asset asset = getAsset(id);
        asset.update(request.name(), request.zone(), request.location(), request.category(), request.latitude(),
                request.longitude(), request.condition());
        return toResponse(assetRepository.save(asset));
    }

    @Transactional
    public void delete(Long id) {
        Asset asset = getAsset(id);
        assetRepository.delete(asset);
    }

    private Asset getAsset(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asset " + id + " was not found"));
    }

    private static AssetResponse toResponse(Asset asset) {
        return new AssetResponse(asset.getId(), asset.getName(), asset.getZone(), asset.getLocation(),
                asset.getCategory(), asset.getLatitude(), asset.getLongitude(), asset.getCondition(), asset.getPhotoUrl());
    }
}
