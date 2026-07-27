package com.notification.Notification.Service.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class MissingUserContextException extends RuntimeException {
    public MissingUserContextException(String message) {
        super(message);
    }
}
