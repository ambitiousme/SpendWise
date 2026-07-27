package com.expense.Expense.Service.Exception;

public class ExceptionConstants {
    public static final String EXPENSE_NOT_FOUND = "Expense not found or you do not have access to it.";
    public static final String INVALID_DATE_RANGE = "The 'from' date must be before the 'to' date.";
    public static final String AMOUNT_OR_UNIT_PRICE_REQUIRED = "Provide either 'amount' or 'unitPrice' (with quantity) for the expense.";
    public static final String MISSING_USER_CONTEXT = "Missing authenticated user context. This service must be accessed through the API Gateway.";
    public static final String SOMETHING_WENT_WRONG = "Something went wrong. Please try again.";
}
