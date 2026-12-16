package com.aegis.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.aegis.infrastructure.model.AssetCategory;

import com.aegis.infrastructure.model.Asset;

/** PLACEHOLDER repository interface; replace/adapt to Dev B's finalized repository. */
public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByCategoryOrderByIdAsc(AssetCategory category);
}
