package com.example.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                // Disable CSRF as we're using JWT tokens
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                // Authorization - Only allow specific public endpoints
                .authorizeExchange(exchange -> exchange
                        // Public endpoints - no authentication needed
                        .pathMatchers("/actuator/health").permitAll()
                        .pathMatchers("/health").permitAll()
                        .pathMatchers("/api/auth/register").permitAll()
                        .pathMatchers("/api/auth/login").permitAll()
                        // GET requests for products, categories, reviews (read-only)
                        .pathMatchers("GET", "/api/products/**").permitAll()
                        .pathMatchers("GET", "/api/categories/**").permitAll()
                        .pathMatchers("GET", "/api/reviews/**").permitAll()
                        // All other endpoints require authentication (JWT filter will handle)
                        .anyExchange().denyAll()
                )
                .build();
    }
}
