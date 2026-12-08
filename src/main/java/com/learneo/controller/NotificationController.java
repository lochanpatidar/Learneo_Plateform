
package com.learneo.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.NotificationResponse;
import com.learneo.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Get logged-in user's all notifications
    @GetMapping
    public List<NotificationResponse> getNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.getNotifications(
                userDetails.getUsername());
    }

    // Get logged-in user's unread notifications
    @GetMapping("/unread")
    public List<NotificationResponse> getUnreadNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.getUnreadNotifications(
                userDetails.getUsername());
    }

    // Get logged-in user's unread count
    @GetMapping("/unread-count")
    public long getUnreadCount(
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.getUnreadCount(
                userDetails.getUsername());
    }

    // Mark one notification as read
    @PutMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.markAsRead(
                notificationId, userDetails.getUsername());
    }

    // Mark all logged-in user's notifications as read
    @PutMapping("/read-all")
    public String markAllAsRead(
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.markAllAsRead(
                userDetails.getUsername());
    }

    // Delete one notification
    @DeleteMapping("/{notificationId}")
    public String deleteNotification(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.deleteNotification(
                notificationId, userDetails.getUsername());
    }
}
