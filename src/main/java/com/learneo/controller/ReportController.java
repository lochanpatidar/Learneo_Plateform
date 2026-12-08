
package com.learneo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.ReportDTO;
import com.learneo.dto.ReportResponse;
import com.learneo.service.ReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Create report - logged-in user
    @PostMapping
    public ResponseEntity<ReportResponse> createReport(
            @RequestBody ReportDTO dto,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                reportService.createReport(dto, email));
    }

    // Get reports submitted by logged-in user
    @GetMapping("/my")
    public ResponseEntity<List<ReportResponse>> getMyReports(
            Authentication authentication) {

        return ResponseEntity.ok(
                reportService.getMyReports(authentication.getName()));
    }

    // Get reports against a user - ADMIN only
    @GetMapping("/reported-user/{userId}")
    public ResponseEntity<List<ReportResponse>> getReportsAgainstUser(
            @PathVariable Long userId,
            Authentication authentication) {

        checkAdmin(authentication);

        return ResponseEntity.ok(
                reportService.getReportsAgainstUser(userId));
    }

    // Get all reports - ADMIN only
    @GetMapping
    public ResponseEntity<List<ReportResponse>> getAllReports(
            Authentication authentication) {

        checkAdmin(authentication);

        return ResponseEntity.ok(reportService.getAllReports());
    }

    // Update report status - ADMIN only
    @PutMapping("/{reportId}/status")
    public ResponseEntity<ReportResponse> updateReportStatus(
            @PathVariable Long reportId,
            @RequestParam String status,
            Authentication authentication) {

        checkAdmin(authentication);

        return ResponseEntity.ok(
                reportService.updateReportStatus(reportId, status));
    }

    private void checkAdmin(Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException(
                    "Only admin can perform this operation");
        }
    }
}
