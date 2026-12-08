
package com.learneo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.NotificationDTO;
import com.learneo.dto.NotificationResponse;
import com.learneo.entity.Notification;
import com.learneo.entity.User;
import com.learneo.repository.NotificationRepository;
import com.learneo.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // Find authenticated user using JWT username/email
    private User getAuthenticatedUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Internal notification creation for other backend services
    @Transactional
    public NotificationResponse createNotification(NotificationDTO dto) {

        if (dto == null || dto.getUserId() == null) {
            throw new IllegalArgumentException(
                    "Notification user is required");
        }

        if (dto.getTitle() == null || dto.getTitle().isBlank()
                || dto.getMessage() == null || dto.getMessage().isBlank()
                || dto.getType() == null || dto.getType().isBlank()) {

            throw new IllegalArgumentException(
                    "Title, message and type are required");
        }

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setTitle(dto.getTitle());
        notification.setMessage(dto.getMessage());
        notification.setType(dto.getType());
        notification.setReferenceId(dto.getReferenceId());
        notification.setIsRead(false);

        return convertToResponse(
                notificationRepository.save(notification));
    }

    // Get authenticated user's notifications
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(String email) {

        User user = getAuthenticatedUser(email);

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get authenticated user's unread notifications
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(
            String email) {

        User user = getAuthenticatedUser(email);

        return notificationRepository
                .findByUserIdAndIsReadOrderByCreatedAtDesc(
                        user.getId(), false)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Count authenticated user's unread notifications
    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {

        User user = getAuthenticatedUser(email);

        return notificationRepository
                .countByUserIdAndIsRead(user.getId(), false);
    }

    // Mark notification as read
    @Transactional
    public NotificationResponse markAsRead(
            Long notificationId, String email) {

        User user = getAuthenticatedUser(email);

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You cannot access this notification");
        }

        notification.setIsRead(true);

        return convertToResponse(
                notificationRepository.save(notification));
    }

    // Mark all authenticated user's notifications as read
    @Transactional
    public String markAllAsRead(String email) {

        User user = getAuthenticatedUser(email);

        List<Notification> notifications =
                notificationRepository
                        .findByUserIdAndIsReadOrderByCreatedAtDesc(
                                user.getId(), false);

        for (Notification notification : notifications) {
            notification.setIsRead(true);
        }

        notificationRepository.saveAll(notifications);

        return "All notifications marked as read";
    }

    // Delete notification
    @Transactional
    public String deleteNotification(
            Long notificationId, String email) {

        User user = getAuthenticatedUser(email);

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You cannot delete this notification");
        }

        notificationRepository.delete(notification);

        return "Notification deleted successfully";
    }

    // Convert entity to response
    private NotificationResponse convertToResponse(
            Notification notification) {

        NotificationResponse response = new NotificationResponse();

        response.setId(notification.getId());
        response.setUserId(notification.getUser().getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setType(notification.getType());
        response.setReferenceId(notification.getReferenceId());
        response.setIsRead(notification.getIsRead());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }
}
