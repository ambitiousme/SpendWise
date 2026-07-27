package com.notification.Notification.Service.DTO.Response;

import com.notification.Notification.Service.Enum.Channel;
import com.notification.Notification.Service.Enum.NotificationStatus;
import com.notification.Notification.Service.Enum.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {
    private String notificationId;
    private NotificationType type;
    private Channel channel;
    private String recipient;
    private String subject;
    private String message;
    private NotificationStatus status;
    private LocalDateTime createdAt;
}
