package com.aegis.infrastructure.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** PLACEHOLDER asset schema pending Dev B's finalized entity definition. */
@Entity
@Table(name = "assets")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 300)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AssetStatus status;

    @Version
    private Long version;

    protected Asset() {}

    public Asset(String name, String description, String location, AssetStatus status) {
        this.name = name;
        this.description = description;
        this.location = location;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public AssetStatus getStatus() { return status; }
    public Long getVersion() { return version; }

    public void updateDetails(String name, String description, String location) {
        this.name = name;
        this.description = description;
        this.location = location;
    }
}
