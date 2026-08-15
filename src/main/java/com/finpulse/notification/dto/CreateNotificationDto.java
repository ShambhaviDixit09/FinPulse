package com.finpulse.notification.dto;

import com.finpulse.notification.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new notification.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateNotificationDto {
    @NotNull(message = "Notification type is required")
    private NotificationType notificationType;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    private Long categoryId;

    private Long budgetId;
}
