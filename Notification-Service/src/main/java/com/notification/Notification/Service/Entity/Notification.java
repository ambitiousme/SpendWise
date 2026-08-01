package com.notification.Notification.Service.Entity;

import com.notification.Notification.Service.Enum.Channel;
import com.notification.Notification.Service.Enum.NotificationStatus;
import com.notification.Notification.Service.Enum.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "notifications",
        indexes = {
                @Index(name = "idx_notification_user_id", columnList = "userId")
        },
        uniqueConstraints = {
                // Guards against double-processing the same Kafka record on redelivery/retry:
                // one notification per (type, sourceReference) pair.
                @UniqueConstraint(name = "uq_notification_source", columnNames = {"type", "sourceReference"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String notificationId;

    @Column(nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Channel channel;

    @Column(nullable = false)
    private String recipient;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;

    /// This one will be used for displaying notification to user
    @Column(nullable = false, length = 50)
    private String header;

    /// This one will be used for displaying notification to user
    @Column(nullable = false, length = 100)
    private String body;

    /// The natural key of the triggering event (e.g. the expense id, or a hash of the reset
    /// link/token) used to deduplicate re-delivered Kafka records. See uq_notification_source.
    @Column(nullable = false)
    private String sourceReference;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
