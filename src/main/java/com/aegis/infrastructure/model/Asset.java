package com.aegis.infrastructure.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** JPA mapping for the Flyway-migrated assets table. */
@Entity
@Table(name = "assets")
public class Asset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "asset_id")
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 100)
    private String zone;

    @Column(length = 300)
    private String location;

    @Convert(converter = AssetCategoryConverter.class)
    @Column(length = 30)
    private AssetCategory category;

    @Column(name = "location_lat", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "location_lng", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Convert(converter = AssetConditionConverter.class)
    @Column(name = "condition_status", length = 20)
    private AssetCondition condition;

    @Column(name = "photo_url", length = 255)
    private String photoUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private AppUser createdBy;

    protected Asset() {}

    public Asset(String name, String zone, String location, AssetCategory category, BigDecimal latitude,
            BigDecimal longitude, AssetCondition condition) {
        this.name = name;
        this.zone = zone;
        this.location = location;
        this.category = category;
        this.latitude = latitude;
        this.longitude = longitude;
        this.condition = condition;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getZone() { return zone; }
    public String getLocation() { return location; }
    public AssetCategory getCategory() { return category; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public AssetCondition getCondition() { return condition; }
    public String getPhotoUrl() { return photoUrl; }

    public void update(String name, String zone, String location, AssetCategory category, BigDecimal latitude,
            BigDecimal longitude, AssetCondition condition) {
        this.name = name;
        this.zone = zone;
        this.location = location;
        this.category = category;
        this.latitude = latitude;
        this.longitude = longitude;
        this.condition = condition;
    }
}
