package com.finpulse.notification.service;

import com.finpulse.notification.dto.CreateNotificationDto;
import com.finpulse.notification.dto.GetNotificationDto;
import com.finpulse.notification.dto.UpdateNotificationDto;
import com.finpulse.notification.entity.Notification;
import com.finpulse.notification.enums.NotificationType;
import com.finpulse.notification.repository.INotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for notification operations.
 */
@Service
public class NotificationServiceImpl implements INotificationService {

    private final INotificationRepository notificationRepository;

    @Autowired
    public NotificationServiceImpl(INotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public Notification createNotification(Long userId, CreateNotificationDto createNotificationDto) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (createNotificationDto == null) {
            throw new IllegalArgumentException("Notification data is required");
        }

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setNotificationType(createNotificationDto.getNotificationType());
        notification.setTitle(createNotificationDto.getTitle());
        notification.setMessage(createNotificationDto.getMessage());
        notification.setCategoryId(createNotificationDto.getCategoryId());
        notification.setBudgetId(createNotificationDto.getBudgetId());
        notification.setIsRead(false);

        return notificationRepository.save(notification);
    }

    @Override
    public List<GetNotificationDto> getAllNotificationsByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return notifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public GetNotificationDto getNotificationById(Long userId, Long notificationId) {
        if (userId == null || notificationId == null) {
            throw new IllegalArgumentException("User ID and Notification ID are required");
        }

        Optional<Notification> notification = notificationRepository.findByNotificationIdAndUserId(notificationId, userId);
        if (notification.isEmpty()) {
            throw new IllegalArgumentException("Notification not found for the given user");
        }

        return convertToDto(notification.get());
    }

    @Override
    public Notification updateNotification(Long userId, Long notificationId, UpdateNotificationDto updateNotificationDto) {
        if (userId == null || notificationId == null) {
            throw new IllegalArgumentException("User ID and Notification ID are required");
        }

        if (updateNotificationDto == null) {
            throw new IllegalArgumentException("Notification data is required");
        }

        Optional<Notification> existingNotification = notificationRepository.findByNotificationIdAndUserId(notificationId, userId);
        if (existingNotification.isEmpty()) {
            throw new IllegalArgumentException("Notification not found for the given user");
        }

        Notification notification = existingNotification.get();

        if (updateNotificationDto.getNotificationType() != null) {
            notification.setNotificationType(updateNotificationDto.getNotificationType());
        }
        if (updateNotificationDto.getTitle() != null) {
            notification.setTitle(updateNotificationDto.getTitle());
        }
        if (updateNotificationDto.getMessage() != null) {
            notification.setMessage(updateNotificationDto.getMessage());
        }
        if (updateNotificationDto.getCategoryId() != null) {
            notification.setCategoryId(updateNotificationDto.getCategoryId());
        }
        if (updateNotificationDto.getBudgetId() != null) {
            notification.setBudgetId(updateNotificationDto.getBudgetId());
        }
        if (updateNotificationDto.getIsRead() != null) {
            notification.setIsRead(updateNotificationDto.getIsRead());
        }

        return notificationRepository.save(notification);
    }

    @Override
    public void deleteNotification(Long userId, Long notificationId) {
        if (userId == null || notificationId == null) {
            throw new IllegalArgumentException("User ID and Notification ID are required");
        }

        Optional<Notification> notification = notificationRepository.findByNotificationIdAndUserId(notificationId, userId);
        if (notification.isEmpty()) {
            throw new IllegalArgumentException("Notification not found for the given user");
        }

        notificationRepository.delete(notification.get());
    }

    @Override
    public void deleteAllNotificationsByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        notificationRepository.deleteByUserId(userId);
    }

    @Override
    public List<GetNotificationDto> getUnreadNotificationsByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        List<Notification> unreadNotifications = notificationRepository.findByUserIdAndIsRead(userId, false);
        return unreadNotifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void markNotificationAsRead(Long userId, Long notificationId) {
        if (userId == null || notificationId == null) {
            throw new IllegalArgumentException("User ID and Notification ID are required");
        }

        Optional<Notification> notification = notificationRepository.findByNotificationIdAndUserId(notificationId, userId);
        if (notification.isEmpty()) {
            throw new IllegalArgumentException("Notification not found for the given user");
        }

        Notification notif = notification.get();
        notif.setIsRead(true);
        notificationRepository.save(notif);
    }

    @Override
    public void markAllNotificationsAsRead(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        List<Notification> notifications = notificationRepository.findByUserId(userId);
        notifications.forEach(notification -> notification.setIsRead(true));
        notificationRepository.saveAll(notifications);
    }

    @Override
    public Optional<Notification> findLatestBudgetNotification(Long userId, Long budgetId, NotificationType type) {
        if (userId == null || budgetId == null || type == null) {
            throw new IllegalArgumentException("User ID, Budget ID, and notification type are required");
        }

        return notificationRepository.findFirstByUserIdAndBudgetIdAndNotificationTypeOrderByCreatedAtDesc(
                userId, budgetId, type);
    }

    @Override
    public Notification createBudgetNotification(Long userId, Long budgetId, Long categoryId, 
                                                String title, String message, NotificationType type) {
        if (userId == null || budgetId == null || type == null) {
            throw new IllegalArgumentException("User ID, Budget ID, and notification type are required");
        }

        CreateNotificationDto dto = new CreateNotificationDto();
        dto.setBudgetId(budgetId);
        dto.setCategoryId(categoryId);
        dto.setTitle(title);
        dto.setMessage(message);
        dto.setNotificationType(type);

        return createNotification(userId, dto);
    }

    private GetNotificationDto convertToDto(Notification notification) {
        GetNotificationDto dto = new GetNotificationDto();
        dto.setNotificationId(notification.getNotificationId());
        dto.setUserId(notification.getUserId());
        dto.setCategoryId(notification.getCategoryId());
        dto.setBudgetId(notification.getBudgetId());
        dto.setNotificationType(notification.getNotificationType());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setIsRead(notification.getIsRead());
        dto.setCreatedAt(notification.getCreatedAt());
        return dto;
    }
}
