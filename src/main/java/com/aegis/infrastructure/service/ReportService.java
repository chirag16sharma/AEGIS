package com.aegis.infrastructure.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.aegis.infrastructure.dto.ReportCreateRequest;
import com.aegis.infrastructure.dto.ReportResponse;
import com.aegis.infrastructure.dto.ReportMapResponse;
import com.aegis.infrastructure.model.WorkOrderPriority;
import com.aegis.infrastructure.exception.ResourceNotFoundException;
import com.aegis.infrastructure.model.AppUser;
import com.aegis.infrastructure.model.Report;
import com.aegis.infrastructure.model.ReportStatus;
import com.aegis.infrastructure.model.StatusHistory;
import com.aegis.infrastructure.repository.AppUserRepository;
import com.aegis.infrastructure.repository.ReportRepository;
import com.aegis.infrastructure.repository.StatusHistoryRepository;

@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final AppUserRepository userRepository;
    private final LocalReportPhotoStorage photoStorage;
    private final StatusHistoryRepository historyRepository;

    public ReportService(ReportRepository reportRepository, AppUserRepository userRepository,
            LocalReportPhotoStorage photoStorage, StatusHistoryRepository historyRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.photoStorage = photoStorage;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public ReportResponse create(ReportCreateRequest request, String reporterEmail) {
        AppUser reporter = userRepository.findByEmailIgnoreCase(reporterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));
        MultipartFile photo = request.getPhoto();
        String photoFilename = photo == null || photo.isEmpty() ? null : photoStorage.store(photo);
        Report report = new Report(request.getTitle().trim(), request.getLocation().trim(),
                blankToNull(request.getDescription()), request.getCategory().trim(), request.getLatitude(),
                request.getLongitude(), photoFilename, ReportStatus.REPORTED, reporter, LocalDateTime.now());
        try {
            Report saved = reportRepository.saveAndFlush(report);
            historyRepository.saveAndFlush(new StatusHistory(saved, null, ReportStatus.REPORTED, reporter,
                    saved.getCreatedAt(), "Report submitted"));
            return toResponse(saved);
        } catch (RuntimeException exception) {
            photoStorage.delete(photoFilename);
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> search(ReportStatus status, WorkOrderPriority priority, String category) {
        return reportRepository.search(status, priority, blankToNull(category)).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ReportMapResponse> mapReports() {
        return reportRepository.findAllWithCoordinates().stream().map(report -> new ReportMapResponse(
                report.getId(), report.getTitle(), report.getStatus(), report.getCategory(),
                report.getLatitude(), report.getLongitude())).toList();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ReportResponse toResponse(Report report) {
        return new ReportResponse(report.getId(), report.getTitle(), report.getLocation(), report.getDescription(),
                report.getCategory(), report.getLatitude(), report.getLongitude(), report.getStatus(),
                report.getPriority(), report.getPhotoUrl(), report.getCreatedAt());
    }
}
