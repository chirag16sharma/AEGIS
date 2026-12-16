package com.aegis.infrastructure.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.aegis.infrastructure.dto.DashboardSummaryResponse;
import com.aegis.infrastructure.repository.ReportRepository;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final ReportRepository reports;

    public DashboardService(ReportRepository reports) { this.reports = reports; }

    public DashboardSummaryResponse summary() {
        return new DashboardSummaryResponse(reports.countOpenReports(), reports.countOverdueReports(),
                reports.countUnassignedReports(), reports.averageResponseSeconds(),
                reports.averageResolutionSeconds());
    }
}
