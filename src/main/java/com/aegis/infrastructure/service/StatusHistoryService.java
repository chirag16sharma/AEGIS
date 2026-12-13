package com.aegis.infrastructure.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aegis.infrastructure.dto.StatusHistoryResponse;
import com.aegis.infrastructure.exception.ResourceNotFoundException;
import com.aegis.infrastructure.repository.ReportRepository;
import com.aegis.infrastructure.repository.StatusHistoryRepository;

@Service
public class StatusHistoryService {
    private final ReportRepository reportRepository;
    private final StatusHistoryRepository historyRepository;

    public StatusHistoryService(ReportRepository reportRepository, StatusHistoryRepository historyRepository) {
        this.reportRepository = reportRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> findForReport(Long reportId) {
        if (!reportRepository.existsById(reportId)) {
            throw new ResourceNotFoundException("Report " + reportId + " was not found");
        }
        return historyRepository.findByReport_IdOrderByUpdatedAtAscIdAsc(reportId).stream()
                .map(history -> new StatusHistoryResponse(history.getId(), history.getReport().getId(),
                        history.getFromStatus(), history.getToStatus(), history.getUpdatedBy().getId(),
                        history.getUpdatedBy().getEmail(), history.getUpdatedAt(), history.getNotes()))
                .toList();
    }
}
