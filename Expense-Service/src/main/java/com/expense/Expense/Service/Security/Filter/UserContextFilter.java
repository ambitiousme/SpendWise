package com.expense.Expense.Service.Security.Filter;

import com.expense.Expense.Service.Exception.ApiError;
import com.expense.Expense.Service.Exception.ExceptionConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * The API Gateway validates the caller's JWT and forwards the identity downstream as the
 * X-User-Id / X-User-Roles headers. This service trusts that header (it should only ever be
 * reachable from the Gateway on the internal network) but still verifies it is present, so a
 * misconfigured network path fails closed with a clear 401 instead of leaking data cross-user.
 */
@Component
public class UserContextFilter extends OncePerRequestFilter {

    public static final String USER_ID_ATTRIBUTE = "userId";

    private static final List<String> EXEMPT_PATH_PREFIXES = List.of(
            "/actuator", "/swagger-ui", "/v3/api-docs"
    );

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        if (EXEMPT_PATH_PREFIXES.stream().anyMatch(path::startsWith)) {
            filterChain.doFilter(request, response);
            return;
        }

        String userId = request.getHeader("X-User-Id");

        if (userId == null || userId.isBlank()) {
            writeUnauthorized(request, response);
            return;
        }

        request.setAttribute(USER_ID_ATTRIBUTE, userId);
        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");

        ApiError error = ApiError.builder()
                .path(request.getRequestURI())
                .method(request.getMethod())
                .status(HttpStatus.UNAUTHORIZED.value())
                .message(ExceptionConstants.MISSING_USER_CONTEXT)
                .timestamp(LocalDateTime.now())
                .build();

        objectMapper.writeValue(response.getOutputStream(), error);
    }
}
