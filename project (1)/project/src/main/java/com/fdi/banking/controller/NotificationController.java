package com.fdi.banking.controller;

import com.fdi.banking.dto.NotificationDTO.*;
import com.fdi.banking.security.UserPrincipal;
import com.fdi.banking.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public NotificationPageResponse getNotifications(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false, defaultValue = "false") boolean unreadOnly,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size) {
        return notificationService.getNotifications(principal.getUserId(), unreadOnly, page, size);
    }

    @GetMapping("/unread-count")
    public UnreadCountResponse getUnreadCount(@AuthenticationPrincipal UserPrincipal principal) {
        return notificationService.getUnreadCount(principal.getUserId());
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markAsRead(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return notificationService.markAsRead(id, principal.getUserId());
    }

    @PostMapping("/read-all")
    public MarkAllReadResponse markAllAsRead(@AuthenticationPrincipal UserPrincipal principal) {
        return notificationService.markAllAsRead(principal.getUserId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        notificationService.deleteNotification(id, principal.getUserId());
        return ResponseEntity.noContent().build();
    }
}

