
package com.learneo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.SessionDTO;
import com.learneo.dto.SessionResponse;
import com.learneo.entity.LearningRequest;
import com.learneo.entity.Notification;
import com.learneo.entity.Session;
import com.learneo.entity.User;
import com.learneo.repository.LearningRequestRepository;
import com.learneo.repository.SessionRepository;
import com.learneo.repository.UserRepository;
import com.learneo.repository.NotificationRepository;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public SessionService(
            SessionRepository sessionRepository,
            LearningRequestRepository learningRequestRepository,
            UserRepository userRepository,
            NotificationRepository notificationRepository) {

        this.sessionRepository = sessionRepository;
        this.learningRequestRepository = learningRequestRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void verifyParticipant(Session session, User user) {
        boolean isLearner =
                session.getLearner().getId().equals(user.getId());

        boolean isTeacher =
                session.getTeacher().getId().equals(user.getId());

        if (!isLearner && !isTeacher) {
            throw new AccessDeniedException(
                    "You are not part of this session");
        }
    }

    @Transactional
    public SessionResponse createSession(
            SessionDTO dto, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        if (dto.getUserId() == null
                || !user.getId().equals(dto.getUserId())) {
            throw new AccessDeniedException(
                    "You can only create a session as yourself");
        }

        LearningRequest request =
                learningRequestRepository.findById(dto.getRequestId())
                .orElseThrow(() ->
                        new RuntimeException("Learning request not found"));

        if (!"ACCEPTED".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Learning request must be accepted first");
        }

        if (!request.getLearner().getId().equals(user.getId())
                && !request.getTeacher().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You are not part of this learning request");
        }

        if (dto.getStartTime() == null
                || dto.getDurationMinutes() == null
                || dto.getDurationMinutes() <= 0) {
            throw new IllegalArgumentException(
                    "Valid start time and duration are required");
        }

        if (!dto.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Session must be scheduled in the future");
        }

        Session session = new Session();
        session.setLearningRequest(request);
        session.setLearner(request.getLearner());
        session.setTeacher(request.getTeacher());
        session.setStartTime(dto.getStartTime());
        session.setDurationMinutes(dto.getDurationMinutes());
        session.setMeetingLink(dto.getMeetingLink());
        session.setStatus("PENDING");

        Session savedSession = sessionRepository.save(session);

        User receiver = getOtherParticipant(request, user);

        sendNotification(
                receiver,
                "New Session Scheduled",
                user.getName() + " has scheduled a learning session.",
                "SESSION_SCHEDULED",
                savedSession.getId());

        return convertToResponse(savedSession, user.getId());
    }

    public SessionResponse getSessionById(
            Long id, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        Session session = sessionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Session not found"));

        verifyParticipant(session, user);

        return convertToResponse(session, user.getId());
    }

    public List<SessionResponse> getUserSessions(
            Long userId, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        if (!user.getId().equals(userId)) {
            throw new AccessDeniedException(
                    "You can only view your own sessions");
        }

        return sessionRepository
                .findByLearnerIdOrTeacherIdOrderByStartTimeAsc(userId, userId)
                .stream()
                .map(session -> convertToResponse(session, user.getId()))
                .collect(Collectors.toList());
    }

    public List<SessionResponse> getRequestSessions(
            Long requestId, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        LearningRequest request = learningRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Learning request not found"));

        if (!request.getLearner().getId().equals(user.getId())
                && !request.getTeacher().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You are not part of this learning request");
        }

        return sessionRepository
                .findByLearningRequestIdOrderByStartTimeAsc(requestId)
                .stream()
                .map(session -> convertToResponse(session, user.getId()))
                .collect(Collectors.toList());
    }

    @Transactional
    public SessionResponse updateStatus(
            Long sessionId, String authenticatedEmail, String newStatus) {

        User user = getAuthenticatedUser(authenticatedEmail);

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new RuntimeException("Session not found"));

        verifyParticipant(session, user);

        boolean isLearner =
                session.getLearner().getId().equals(user.getId());

        String normalizedStatus = newStatus == null
                ? ""
                : newStatus.toUpperCase(Locale.ROOT);

        if (!List.of("CONFIRMED", "REJECTED", "CANCELLED", "COMPLETED")
                .contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid session status");
        }

        if ("PENDING".equals(session.getStatus())) {

            if (!"CONFIRMED".equals(normalizedStatus)
                    && !"REJECTED".equals(normalizedStatus)
                    && !"CANCELLED".equals(normalizedStatus)) {
                throw new IllegalArgumentException(
                        "Invalid action for pending session");
            }

            // Only the teacher can confirm or reject a pending session.
            if (("CONFIRMED".equals(normalizedStatus)
                    || "REJECTED".equals(normalizedStatus))
                    && !session.getTeacher().getId().equals(user.getId())) {
                throw new AccessDeniedException(
                        "Only the teacher can confirm or reject a session");
            }

        } else if ("CONFIRMED".equals(session.getStatus())) {

            if (!"CANCELLED".equals(normalizedStatus)
                    && !"COMPLETED".equals(normalizedStatus)) {
                throw new IllegalArgumentException(
                        "Confirmed session can only be cancelled or completed");
            }

        } else {
            throw new IllegalArgumentException("Session is already closed");
        }

        if ("CONFIRMED".equals(normalizedStatus)) {

            LocalDateTime endTime = session.getStartTime()
                    .plusMinutes(session.getDurationMinutes());

            boolean overlap = sessionRepository
                    .findByTeacherIdAndStatus(
                            session.getTeacher().getId(), "CONFIRMED")
                    .stream()
                    .anyMatch(existing ->
                            !existing.getId().equals(sessionId)
                            && existing.getStartTime().isBefore(endTime)
                            && existing.getStartTime()
                                    .plusMinutes(existing.getDurationMinutes())
                                    .isAfter(session.getStartTime()));

            if (overlap) {
                throw new IllegalArgumentException(
                        "Teacher already has a confirmed session at this time");
            }
        }

        session.setStatus(normalizedStatus);

        Session updatedSession = sessionRepository.save(session);

        if ("COMPLETED".equals(normalizedStatus)) {

            sendNotification(
                    session.getLearner(),
                    "Session Completed",
                    "Your learning session is completed. Please share your review.",
                    "SESSION_COMPLETED",
                    session.getId());

            sendNotification(
                    session.getTeacher(),
                    "Session Completed",
                    "Your learning session is completed. Please share your review.",
                    "SESSION_COMPLETED",
                    session.getId());

        } else {

            User receiver = isLearner
                    ? session.getTeacher()
                    : session.getLearner();

            String title = "Session " + normalizedStatus;
            String message = user.getName()
                    + " has " + normalizedStatus.toLowerCase(Locale.ROOT)
                    + " your session.";

            sendNotification(
                    receiver,
                    title,
                    message,
                    "SESSION_" + normalizedStatus,
                    session.getId());
        }

        return convertToResponse(updatedSession, user.getId());
    }

    private User getOtherParticipant(LearningRequest request, User user) {
        if (user.getId().equals(request.getLearner().getId())) {
            return request.getTeacher();
        }

        return request.getLearner();
    }

    private void sendNotification(
            User receiver,
            String title,
            String message,
            String type,
            Long referenceId) {

        Notification notification = new Notification();
        notification.setUser(receiver);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceId(referenceId);

        notificationRepository.save(notification);
    }

    private SessionResponse convertToResponse(
            Session session, Long createdById) {

        SessionResponse response = new SessionResponse();

        response.setId(session.getId());
        response.setRequestId(session.getLearningRequest().getId());
        response.setLearnerId(session.getLearner().getId());
        response.setLearnerName(session.getLearner().getName());
        response.setTeacherId(session.getTeacher().getId());
        response.setTeacherName(session.getTeacher().getName());
        response.setCreatedById(createdById);
        response.setStartTime(session.getStartTime());
        response.setDurationMinutes(session.getDurationMinutes());
        response.setMeetingLink(session.getMeetingLink());
        response.setStatus(session.getStatus());
        response.setCreatedAt(session.getCreatedAt());

        return response;
    }
}
