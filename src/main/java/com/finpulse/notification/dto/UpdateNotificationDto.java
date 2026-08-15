package com.finpulse.notification.dto;

import com.finpulse.notification.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating an existing notification.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateNotificationDto {
    private NotificationType notificationType;

    private String title;

    private String message;

    private Long categoryId;

    private Long budgetId;

    private Boolean isRead;
}
