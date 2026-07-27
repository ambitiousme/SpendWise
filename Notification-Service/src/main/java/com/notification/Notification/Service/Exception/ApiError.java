package com.notification.Notification.Service.Exception;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ApiError {
    private String path;
    private String method;
    private int status;
    private String message;
    private LocalDateTime timestamp;
}
