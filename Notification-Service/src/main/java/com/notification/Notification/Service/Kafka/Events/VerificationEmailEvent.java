package com.notification.Notification.Service.Kafka.Events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificationEmailEvent {
    private String userId;
    private String email;
    private String username;
    private String name;
    private String verificationLink;
}
