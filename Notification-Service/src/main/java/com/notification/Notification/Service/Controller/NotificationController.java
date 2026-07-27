package com.notification.Notification.Service.Controller;

import com.notification.Notification.Service.DTO.Response.NotificationResponse;
import com.notification.Notification.Service.DTO.Response.PagedResponse;
import com.notification.Notification.Service.Security.CurrentUser;
import com.notification.Notification.Service.Service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
@Tag(name = "Notifications", description = "Read-only history of notifications delivered to the current user")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @Operation(summary = "List the current user's notification history, most recent first")
    public ResponseEntity<PagedResponse<NotificationResponse>> getNotifications(
            @CurrentUser String userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(notificationService.getNotifications(userId, pageable));
    }
}
