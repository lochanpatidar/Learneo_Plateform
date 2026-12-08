
package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.Report;

public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    List<Report> findByReportedUserIdOrderByCreatedAtDesc(Long reportedUserId);

    List<Report> findByStatusOrderByCreatedAtDesc(String status);

    long countByStatus(String status);
}
