package com.Gateway.security.config;



import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity // Activates WebFlux reactive security
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for stateless microservices
                .authorizeExchange(exchanges -> exchanges

                        .pathMatchers("/auth/signin", "/auth/signup", "/auth/refresh","/").permitAll()
                        .pathMatchers("/admin/**", "/users/all").hasRole("ADMIN")
                        .pathMatchers("/me/**").hasAnyRole("USER", "ADMIN")
                        .anyExchange().authenticated()
                );

        return http.build();
    }
}
