package com.aegis.infrastructure.model;

import java.time.LocalDate;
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
@Table(name = "work_orders")
public class WorkOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "work_order_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @Convert(converter = WorkOrderPriorityConverter.class)
    @Column(length = 20)
    private WorkOrderPriority priority;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by", nullable = false)
    private AppUser assignedBy;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    protected WorkOrder() {}

    public WorkOrder(Report report, Worker worker, WorkOrderPriority priority, LocalDate dueDate,
            AppUser assignedBy, LocalDateTime assignedAt) {
        this.report = report;
        this.worker = worker;
        this.priority = priority;
        this.dueDate = dueDate;
        this.assignedBy = assignedBy;
        this.assignedAt = assignedAt;
    }

    public Long getId() { return id; }
    public Report getReport() { return report; }
    public Worker getWorker() { return worker; }
    public WorkOrderPriority getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public AppUser getAssignedBy() { return assignedBy; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
}
