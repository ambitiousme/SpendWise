package com.expense.Expense.Service.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Thrown if a request reaches this service without an X-User-Id header, meaning it either
// bypassed the Gateway or the Gateway failed to authenticate it. Defense in depth.
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class MissingUserContextException extends RuntimeException {
    public MissingUserContextException(String message) {
        super(message);
    }
}
