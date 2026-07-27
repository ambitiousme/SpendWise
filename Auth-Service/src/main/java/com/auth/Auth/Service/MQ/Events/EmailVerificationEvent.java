package com.auth.Auth.Service.MQ.Events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmailVerificationEvent {
    private String userId;
    private String email;
    private String username;
    private String name;
    private String verificationLink;
}
