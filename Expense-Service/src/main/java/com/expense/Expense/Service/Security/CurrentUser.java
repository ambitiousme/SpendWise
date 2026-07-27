package com.expense.Expense.Service.Security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotate a String controller-method parameter with this to have it populated with the
 * current user's id, as set by {@link com.expense.Expense.Service.Security.Filter.UserContextFilter}.
 *
 * Example: {@code public ResponseEntity<?> get(@CurrentUser String userId) }
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface CurrentUser {
}
