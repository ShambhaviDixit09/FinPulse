package com.finpulse.notification.dto;

import com.finpulse.notification.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for returning notification data to the client.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetNotificationDto {
    private Long notificationId;

    private Long userId;

    private Long categoryId;

    private Long budgetId;

    private NotificationType notificationType;

    private String title;

    private String message;

    private Boolean isRead;

    private LocalDateTime createdAt;
}
