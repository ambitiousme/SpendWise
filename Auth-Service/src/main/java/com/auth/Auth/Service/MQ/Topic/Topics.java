package com.auth.Auth.Service.MQ.Topic;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Topics {
    EMAIL_VERIFICATION_TOPIC("email-verification-topic"),
    PASSWORD_RESET_TOPIC("password-reset-topic");

    private final String topic;
}
