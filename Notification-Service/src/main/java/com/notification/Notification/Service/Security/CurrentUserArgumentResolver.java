package com.notification.Notification.Service.Security;

import com.notification.Notification.Service.Exception.ExceptionConstants;
import com.notification.Notification.Service.Exception.MissingUserContextException;
import com.notification.Notification.Service.Security.Filter.UserContextFilter;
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
        Object userId = request != null ? request.getAttribute(UserContextFilter.USER_ID_ATTRIBUTE) : null;

        if (userId == null) {
            throw new MissingUserContextException(ExceptionConstants.MISSING_USER_CONTEXT);
        }

        return userId;
    }
}
