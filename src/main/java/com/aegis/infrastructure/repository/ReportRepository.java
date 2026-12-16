package com.aegis.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;

import com.aegis.infrastructure.model.Report;
import com.aegis.infrastructure.model.ReportStatus;
import com.aegis.infrastructure.model.WorkOrderPriority;

public interface ReportRepository extends JpaRepository<Report, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Report r where r.id = :id")
    Optional<Report> findByIdForUpdate(@Param("id") Long id);

    @Query("select r from Report r where (:status is null or r.status = :status) "
            + "and (:priority is null or r.priority = :priority) "
            + "and (:category is null or lower(r.category) = lower(:category)) order by r.createdAt desc")
    List<Report> search(@Param("status") ReportStatus status, @Param("priority") WorkOrderPriority priority,
            @Param("category") String category);

    @Query(value = "select count(*) from reports r where r.status not in ('completed','verified')", nativeQuery = true)
    long countOpenReports();

    @Query(value = "select count(distinct r.report_id) from reports r join work_orders w on w.report_id=r.report_id "
            + "where w.due_date < current_date and r.status not in ('completed','verified')", nativeQuery = true)
    long countOverdueReports();

    @Query(value = "select count(*) from reports r where r.status in ('reported','under_review') "
            + "and not exists (select 1 from work_orders w where w.report_id=r.report_id)", nativeQuery = true)
    long countUnassignedReports();

    @Query(value = "select avg(timestampdiff(second, r.created_at, h.first_response)) "
            + "from reports r join (select report_id, min(updated_at) first_response from status_history "
            + "where status <> 'reported' group by report_id) h on h.report_id=r.report_id", nativeQuery = true)
    Double averageResponseSeconds();

    @Query(value = "select avg(timestampdiff(second, r.created_at, h.resolved_at)) "
            + "from reports r join (select report_id, min(updated_at) resolved_at from status_history "
            + "where status = 'verified' group by report_id) h on h.report_id=r.report_id", nativeQuery = true)
    Double averageResolutionSeconds();

    @Query("select r from Report r where r.latitude is not null and r.longitude is not null order by r.id")
    List<Report> findAllWithCoordinates();
}
