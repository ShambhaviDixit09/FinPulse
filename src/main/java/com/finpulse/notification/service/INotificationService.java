package com.finpulse.notification.service;

import com.finpulse.notification.dto.CreateNotificationDto;
import com.finpulse.notification.dto.GetNotificationDto;
import com.finpulse.notification.dto.UpdateNotificationDto;
import com.finpulse.notification.entity.Notification;
import com.finpulse.notification.enums.NotificationType;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for notification operations.
 */
public interface INotificationService {
    Notification createNotification(Long userId, CreateNotificationDto createNotificationDto);

    List<GetNotificationDto> getAllNotificationsByUserId(Long userId);

    GetNotificationDto getNotificationById(Long userId, Long notificationId);

    Notification updateNotification(Long userId, Long notificationId, UpdateNotificationDto updateNotificationDto);

    void deleteNotification(Long userId, Long notificationId);

    void deleteAllNotificationsByUserId(Long userId);

    List<GetNotificationDto> getUnreadNotificationsByUserId(Long userId);

    void markNotificationAsRead(Long userId, Long notificationId);

    void markAllNotificationsAsRead(Long userId);

    // Budget notification helper methods
    Optional<Notification> findLatestBudgetNotification(Long userId, Long budgetId, NotificationType type);

    Notification createBudgetNotification(Long userId, Long budgetId, Long categoryId, 
                                         String title, String message, NotificationType type);
}
