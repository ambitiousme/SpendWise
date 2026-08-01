package com.Gateway.security.Component;

import com.Gateway.security.util.JwtUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtServerAuthenticationConverter implements ServerAuthenticationConverter {

    private final JwtUtil jwtUtil;

    public JwtServerAuthenticationConverter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Authentication> convert(ServerWebExchange exchange) {
        String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return Mono.empty(); // no token -> authorizeExchange decides (401 if route requires auth)
        }

        String token = header.substring(7);

        return Mono.fromCallable(() -> {
            if (!jwtUtil.validateToken(token)) {
                throw new BadCredentialsException("Invalid token");
            }
            String userId = jwtUtil.extractUserId(token);
            List<SimpleGrantedAuthority> authorities = jwtUtil.extractRoles(token).stream()
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .collect(Collectors.toList());
            return (Authentication) new UsernamePasswordAuthenticationToken(userId, token, authorities);
        });
    }
}
