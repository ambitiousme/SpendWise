package com.expense.Expense.Service.Security;

import com.expense.Expense.Service.Exception.ExceptionConstants;
import com.expense.Expense.Service.Exception.MissingUserContextException;
import com.expense.Expense.Service.Security.Filter.UserContextFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
                && parameter.getParameterType().equals(String.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                   NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {

        HttpServletRequest request = (HttpServletRequest) webRequest.getNativeRequest();

        String userId = request.getHeader("X-User-Id");

        if (userId == null || userId.isBlank()) {
            throw new RuntimeException("Missing User Context from Gateway.");
        }

        return userId;
    }
}
