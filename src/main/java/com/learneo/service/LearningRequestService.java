
package com.learneo.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.LearningRequestDTO;
import com.learneo.entity.LearningRequest;
import com.learneo.entity.Notification;
import com.learneo.entity.User;
import com.learneo.entity.Skill;
import com.learneo.repository.LearningRequestRepository;
import com.learneo.repository.UserRepository;
import com.learneo.repository.SkillRepository;
import com.learneo.repository.UserSkillRepository;
import com.learneo.repository.NotificationRepository;
import com.learneo.exception.ResourceAlreadyExistsException;

@Service
public class LearningRequestService {

    private final LearningRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final NotificationRepository notificationRepository;

    public LearningRequestService(
            LearningRequestRepository requestRepository,
            UserRepository userRepository,
            SkillRepository skillRepository,
            UserSkillRepository userSkillRepository,
            NotificationRepository notificationRepository) {

        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.notificationRepository = notificationRepository;
    }

    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void verifyParticipant(LearningRequest request, User user) {
        boolean isLearner =
                request.getLearner().getId().equals(user.getId());

        boolean isTeacher =
                request.getTeacher().getId().equals(user.getId());

        if (!isLearner && !isTeacher) {
            throw new AccessDeniedException(
                    "You are not part of this learning request");
        }
    }

    @Transactional
    public LearningRequest createRequest(
            LearningRequestDTO dto, String authenticatedEmail) {

        User authenticatedUser = getAuthenticatedUser(authenticatedEmail);

        if (dto.getLearnerId() == null
                || !authenticatedUser.getId().equals(dto.getLearnerId())) {
            throw new AccessDeniedException(
                    "You can only create a request for yourself");
        }

        User learner = authenticatedUser;

        User teacher = userRepository.findById(dto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Skill skill = skillRepository.findById(dto.getSkillId())
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        if (learner.getId().equals(teacher.getId())) {
            throw new IllegalArgumentException(
                    "You cannot send request to yourself");
        }

        boolean isTeacher = userSkillRepository
                .existsByUserIdAndSkillIdAndSkillType(
                        teacher.getId(), skill.getId(), "TEACH");

        if (!isTeacher) {
            throw new IllegalArgumentException(
                    "This user is not registered as a teacher for this skill");
        }

        if (requestRepository
                .existsByLearnerIdAndTeacherIdAndSkillIdAndStatus(
                        learner.getId(), teacher.getId(),
                        skill.getId(), "PENDING")) {

            throw new ResourceAlreadyExistsException(
                    "A pending learning request already exists");
        }

        LearningRequest request = new LearningRequest();
        request.setLearner(learner);
        request.setTeacher(teacher);
        request.setSkill(skill);
        request.setMessage(dto.getMessage());
        request.setStatus("PENDING");

        LearningRequest savedRequest = requestRepository.save(request);

        Notification notification = new Notification();
        notification.setUser(teacher);
        notification.setTitle("New Learning Request");
        notification.setMessage(
                learner.getName() + " sent you a learning request for "
                + skill.getName());
        notification.setType("LEARNING_REQUEST");
        notification.setReferenceId(savedRequest.getId());

        notificationRepository.save(notification);

        return savedRequest;
    }

    public List<LearningRequest> getLearnerRequests(
            Long learnerId, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        if (!user.getId().equals(learnerId)) {
            throw new AccessDeniedException(
                    "You can only view your own learner requests");
        }

        return requestRepository.findByLearnerId(learnerId);
    }

    public List<LearningRequest> getTeacherRequests(
            Long teacherId, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        if (!user.getId().equals(teacherId)) {
            throw new AccessDeniedException(
                    "You can only view your own teacher requests");
        }

        return requestRepository.findByTeacherId(teacherId);
    }

    public LearningRequest getRequestById(
            Long id, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        LearningRequest request = requestRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Request not found"));

        verifyParticipant(request, user);

        return request;
    }

    @Transactional
    public LearningRequest updateStatus(
            Long id, String status, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        LearningRequest request = requestRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Request not found"));

        // Only the teacher can accept or reject the request.
        if (!request.getTeacher().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "Only the teacher can accept or reject this request");
        }

        String normalizedStatus = status == null
                ? ""
                : status.toUpperCase(Locale.ROOT);

        if (!"ACCEPTED".equals(normalizedStatus)
                && !"REJECTED".equals(normalizedStatus)) {
            throw new IllegalArgumentException(
                    "Status must be ACCEPTED or REJECTED");
        }

        if (!"PENDING".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending requests can be updated");
        }

        request.setStatus(normalizedStatus);

        LearningRequest updatedRequest = requestRepository.save(request);

        Notification notification = new Notification();
        notification.setUser(request.getLearner());
        notification.setTitle("Learning Request " + normalizedStatus);
        notification.setMessage(
                request.getTeacher().getName()
                + " has " + normalizedStatus.toLowerCase(Locale.ROOT)
                + " your request for "
                + request.getSkill().getName());
        notification.setType("LEARNING_REQUEST_" + normalizedStatus);
        notification.setReferenceId(request.getId());

        notificationRepository.save(notification);

        return updatedRequest;
    }
}
