package com.notification.Notification.Service.Kafka.Events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Local copy of Auth-Service's event shape. Deliberately not a shared library dependency --
// each service owns its side of the contract, and the "passwordResetEvent" type alias
// (configured in both services' application.yaml) is what actually binds them together.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetEvent {
    private String userId;
    private String email;
    private String username;
    private String name;
    private String resetLink;
}
