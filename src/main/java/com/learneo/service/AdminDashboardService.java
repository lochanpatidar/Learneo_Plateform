
package com.learneo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.AdminDashboardResponse;
import com.learneo.repository.UserRepository;
import com.learneo.repository.SkillRepository;
import com.learneo.repository.LearningRequestRepository;
import com.learneo.repository.SessionRepository;
import com.learneo.repository.ReportRepository;
import com.learneo.repository.PaymentRepository;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final SessionRepository sessionRepository;
    private final ReportRepository reportRepository;
    private final PaymentRepository paymentRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            SkillRepository skillRepository,
            LearningRequestRepository learningRequestRepository,
            SessionRepository sessionRepository,
            ReportRepository reportRepository,
            PaymentRepository paymentRepository) {

        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.learningRequestRepository = learningRequestRepository;
        this.sessionRepository = sessionRepository;
        this.reportRepository = reportRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {

        AdminDashboardResponse response =
                new AdminDashboardResponse();

        response.setTotalUsers(userRepository.count());

        response.setTotalSkills(skillRepository.count());

        response.setTotalLearningRequests(
                learningRequestRepository.count());

        response.setTotalSessions(sessionRepository.count());

        response.setTotalReports(reportRepository.count());

        response.setPendingReports(
                reportRepository.countByStatus("PENDING"));

        response.setTotalPayments(paymentRepository.count());

        return response;
    }
}
