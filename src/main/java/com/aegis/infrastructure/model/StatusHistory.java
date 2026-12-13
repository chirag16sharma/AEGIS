package com.aegis.infrastructure.model;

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
@Table(name = "status_history")
public class StatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @Convert(converter = ReportStatusConverter.class)
    @Column(name = "from_status", length = 30)
    private ReportStatus fromStatus;

    @Convert(converter = ReportStatusConverter.class)
    @Column(name = "status", nullable = false, length = 50)
    private ReportStatus toStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", nullable = false)
    private AppUser updatedBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    protected StatusHistory() {}

    public StatusHistory(Report report, ReportStatus fromStatus, ReportStatus toStatus,
            AppUser updatedBy, LocalDateTime updatedAt, String notes) {
        this.report = report;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.updatedBy = updatedBy;
        this.updatedAt = updatedAt;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public Report getReport() { return report; }
    public ReportStatus getFromStatus() { return fromStatus; }
    public ReportStatus getToStatus() { return toStatus; }
    public AppUser getUpdatedBy() { return updatedBy; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getNotes() { return notes; }
}
