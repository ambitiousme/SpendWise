package com.notification.Notification.Service.Repository;

import com.notification.Notification.Service.Entity.Notification;
import com.notification.Notification.Service.Enum.NotificationStatus;
import com.notification.Notification.Service.Enum.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    boolean existsByTypeAndSourceReference(NotificationType type, String sourceReference);

    Page<Notification> findByUserIdAndStatusOrderByCreatedAtDesc(String userId, NotificationStatus status, Pageable pageable);
}
