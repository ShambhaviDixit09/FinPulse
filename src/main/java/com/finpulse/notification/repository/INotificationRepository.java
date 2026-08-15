package com.finpulse.notification.repository;

import com.finpulse.notification.entity.Notification;
import com.finpulse.notification.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Notification entity.
 */
@Repository
public interface INotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserId(Long userId);

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Notification> findByNotificationIdAndUserId(Long notificationId, Long userId);

    List<Notification> findByUserIdAndIsRead(Long userId, Boolean isRead);

    void deleteByUserId(Long userId);

    // Budget notification helper methods
    Optional<Notification> findFirstByUserIdAndBudgetIdAndNotificationTypeOrderByCreatedAtDesc(
            Long userId, Long budgetId, NotificationType type);

    List<Notification> findByUserIdAndBudgetIdOrderByCreatedAtDesc(Long userId, Long budgetId);
}
