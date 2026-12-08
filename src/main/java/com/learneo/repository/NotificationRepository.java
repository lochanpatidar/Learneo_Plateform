
package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.learneo.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByUserIdAndIsReadOrderByCreatedAtDesc(
            Long userId, Boolean isRead);

    long countByUserIdAndIsRead(Long userId, Boolean isRead);
}
