
package com.learneo.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.learneo.dto.ReportDTO;
import com.learneo.dto.ReportResponse;
import com.learneo.entity.Report;
import com.learneo.entity.User;
import com.learneo.repository.ReportRepository;
import com.learneo.repository.UserRepository;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    public ReportService(
            ReportRepository reportRepository,
            UserRepository userRepository) {

        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
    }

    // Get authenticated user
    private User getAuthenticatedUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Create report
    public ReportResponse createReport(
            ReportDTO dto,
            String authenticatedEmail) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Report details are required");
        }

        User reporter = getAuthenticatedUser(authenticatedEmail);

        if (dto.getReportedUserId() == null) {
            throw new IllegalArgumentException(
                    "Reported user ID is required");
        }

        User reportedUser = userRepository
                .findById(dto.getReportedUserId())
                .orElseThrow(() ->
                        new RuntimeException("Reported user not found"));

        if (reporter.getId().equals(reportedUser.getId())) {
            throw new IllegalArgumentException(
                    "You cannot report yourself");
        }

        if (dto.getReason() == null || dto.getReason().isBlank()) {
            throw new IllegalArgumentException(
                    "Report reason is required");
        }

        Report report = new Report();

        // Reporter is always the authenticated user
        report.setReporter(reporter);
        report.setReportedUser(reportedUser);
        report.setReason(dto.getReason().trim());
        report.setDescription(dto.getDescription());
        report.setStatus("PENDING");

        return convertToResponse(reportRepository.save(report));
    }

    // Get reports submitted by authenticated user
    public List<ReportResponse> getMyReports(String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        return reportRepository
                .findByReporterIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get reports against a user - ADMIN operation
    public List<ReportResponse> getReportsAgainstUser(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required");
        }

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return reportRepository
                .findByReportedUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get all reports - ADMIN operation
    public List<ReportResponse> getAllReports() {

        return reportRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Update report status - ADMIN operation
    public ReportResponse updateReportStatus(
            Long reportId,
            String status) {

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Report status is required");
        }

        String normalizedStatus =
                status.trim().toUpperCase(Locale.ROOT);

        if (!normalizedStatus.equals("RESOLVED")
                && !normalizedStatus.equals("REJECTED")) {

            throw new IllegalArgumentException(
                    "Status must be RESOLVED or REJECTED");
        }

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() ->
                        new RuntimeException("Report not found"));

        if (!"PENDING".equalsIgnoreCase(report.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending reports can be updated");
        }

        report.setStatus(normalizedStatus);

        return convertToResponse(reportRepository.save(report));
    }

    // Convert entity to response
    private ReportResponse convertToResponse(Report report) {

        ReportResponse response = new ReportResponse();

        response.setId(report.getId());
        response.setReporterId(report.getReporter().getId());
        response.setReporterName(report.getReporter().getName());
        response.setReportedUserId(report.getReportedUser().getId());
        response.setReportedUserName(report.getReportedUser().getName());
        response.setReason(report.getReason());
        response.setDescription(report.getDescription());
        response.setStatus(report.getStatus());
        response.setCreatedAt(report.getCreatedAt());

        return response;
    }
}
