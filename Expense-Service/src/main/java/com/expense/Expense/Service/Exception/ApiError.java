package com.expense.Expense.Service.Exception;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ApiError {
    private String path;
    private String method;
    private int status;
    private String message;
    private LocalDateTime timestamp;
    private List<String> fieldErrors; // populated only for validation failures
}
