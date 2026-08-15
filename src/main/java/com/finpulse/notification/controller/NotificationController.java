package com.finpulse.notification.controller;

import com.finpulse.notification.dto.CreateNotificationDto;
import com.finpulse.notification.dto.GetNotificationDto;
import com.finpulse.notification.dto.UpdateNotificationDto;
import com.finpulse.notification.entity.Notification;
import com.finpulse.notification.service.INotificationService;
import com.finpulse.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for notification endpoints.
 * Exposes notification creation, retrieval, update, and deletion APIs.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final INotificationService notificationService;
    private final JwtUtil jwtUtil;

    @Autowired
    public NotificationController(INotificationService notificationService, JwtUtil jwtUtil) {
        this.notificationService = notificationService;
        this.jwtUtil = jwtUtil;
    }

    private Long extractUserIdFromToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization token is required");
        }
        String token = authorizationHeader.substring(7);
        return jwtUtil.getUserIdFromToken(token);
    }

    /**
     * Create a new notification for the authenticated user.
     *
     * @param createNotificationDto the notification data
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with created notification on success
     */
    @PostMapping("/create")
    public ResponseEntity<?> createNotification(
            @Valid @RequestBody CreateNotificationDto createNotificationDto,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Notification createdNotification = notificationService.createNotification(userId, createNotificationDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdNotification);
    }

    /**
     * Get all notifications for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with list of notification DTOs on success
     */
    @GetMapping
    public ResponseEntity<?> getAllNotifications(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<GetNotificationDto> notifications = notificationService.getAllNotificationsByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(notifications);
    }

    /**
     * Get all notifications for a specific user by user ID.
     *
     * @param userId the user ID
     * @param authorizationHeader the JWT token from Authorization header (for verification)
     * @return ResponseEntity with list of notification DTOs on success
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNotificationsByUserId(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long authenticatedUserId = extractUserIdFromToken(authorizationHeader);
        
        if (!userId.equals(authenticatedUserId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "You are not authorized to access notifications for this user"));
        }
        
        List<GetNotificationDto> notifications = notificationService.getAllNotificationsByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(notifications);
    }

    /**
     * Get a specific notification by ID for the authenticated user.
     *
     * @param notificationId the notification ID
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with notification DTO on success
     */
    @GetMapping("/{notificationId}")
    public ResponseEntity<?> getNotificationById(
            @PathVariable Long notificationId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        GetNotificationDto notification = notificationService.getNotificationById(userId, notificationId);
        return ResponseEntity.status(HttpStatus.OK).body(notification);
    }

    /**
     * Update an existing notification for the authenticated user.
     *
     * @param notificationId the notification ID to update
     * @param updateNotificationDto the updated notification data
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with updated notification on success
     */
    @PutMapping("/{notificationId}")
    public ResponseEntity<?> updateNotification(
            @PathVariable Long notificationId,
            @Valid @RequestBody UpdateNotificationDto updateNotificationDto,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Notification updatedNotification = notificationService.updateNotification(userId, notificationId, updateNotificationDto);
        return ResponseEntity.status(HttpStatus.OK).body(updatedNotification);
    }

    /**
     * Delete a notification for the authenticated user.
     *
     * @param notificationId the notification ID to delete
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message on deletion
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<?> deleteNotification(
            @PathVariable Long notificationId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        notificationService.deleteNotification(userId, notificationId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Notification deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Delete all notifications for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message on deletion
     */
    @DeleteMapping
    public ResponseEntity<?> deleteAllNotifications(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        notificationService.deleteAllNotificationsByUserId(userId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "All notifications deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Get all unread notifications for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with list of unread notification DTOs on success
     */
    @GetMapping("/unread")
    public ResponseEntity<?> getUnreadNotifications(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<GetNotificationDto> unreadNotifications = notificationService.getUnreadNotificationsByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(unreadNotifications);
    }

    /**
     * Mark a specific notification as read.
     *
     * @param notificationId the notification ID to mark as read
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message
     */
    @PutMapping("/{notificationId}/mark-as-read")
    public ResponseEntity<?> markNotificationAsRead(
            @PathVariable Long notificationId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        notificationService.markNotificationAsRead(userId, notificationId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Notification marked as read");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Mark all notifications as read for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message
     */
    @PutMapping("/mark-all-as-read")
    public ResponseEntity<?> markAllNotificationsAsRead(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        notificationService.markAllNotificationsAsRead(userId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "All notifications marked as read");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
