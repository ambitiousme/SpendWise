package com.expense.Expense.Service.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidExpenseDataException extends RuntimeException {
    public InvalidExpenseDataException(String message) {
        super(message);
    }
}
