package com.aegis.infrastructure.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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

@Entity
@Table(name = "reports")
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 300)
    private String location;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String category;

    @Column(name = "location_lat", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "location_lng", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "photo_url", length = 255)
    private String photoUrl;

    @Convert(converter = ReportStatusConverter.class)
    @Column(nullable = false, length = 30)
    private ReportStatus status;

    @Convert(converter = WorkOrderPriorityConverter.class)
    @Column(length = 20)
    private WorkOrderPriority priority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by")
    private AppUser reportedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Report() {}

    public Report(String title, String location, String description, String category, BigDecimal latitude,
            BigDecimal longitude, String photoUrl, ReportStatus status, AppUser reportedBy,
            LocalDateTime createdAt) {
        this.title = title;
        this.location = location;
        this.description = description;
        this.category = category;
        this.latitude = latitude;
        this.longitude = longitude;
        this.photoUrl = photoUrl;
        this.status = status;
        this.reportedBy = reportedBy;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public String getPhotoUrl() { return photoUrl; }
    public ReportStatus getStatus() { return status; }
    public WorkOrderPriority getPriority() { return priority; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void transitionTo(ReportStatus nextStatus) {
        this.status = nextStatus;
    }
}
