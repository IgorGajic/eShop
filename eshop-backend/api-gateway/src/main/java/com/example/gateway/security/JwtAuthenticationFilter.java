package com.example.gateway.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    // ==================== PUBLIC ENDPOINTS ====================
    // These endpoints do NOT require JWT token
    private static final List<String> PUBLIC_ENDPOINTS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/logout",
            "/api/auth/refresh-token",
            "/actuator/health",
            "/health"
    );

    // PROTECTED ENDPOINTS - All other endpoints require authentication
    // Default: Any endpoint not in PUBLIC_ENDPOINTS requires a valid JWT token

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String method = request.getMethod().name();

        log.debug("Processing request: {} {}", method, path);

        // Check if endpoint requires authentication
        if (isPublicEndpoint(path)) {
            log.debug("Public endpoint, skipping authentication: {}", path);
            return chain.filter(exchange);
        }

        // Extract JWT token from Authorization header
        String authHeader = request.getHeaders().getFirst("Authorization");

        if (authHeader == null || authHeader.isEmpty()) {
            log.warn("Missing Authorization header for protected endpoint: {} {}", method, path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        if (!authHeader.startsWith("Bearer ")) {
            log.warn("Invalid Authorization header format for path: {} {}", method, path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7).trim();

        if (token.isEmpty()) {
            log.warn("Empty JWT token provided for path: {} {}", method, path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try {
            // Validate JWT token
            if (!jwtUtil.validateToken(token)) {
                log.warn("Invalid or expired JWT token for path: {} {}", method, path);
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            // Extract user information from token
            String userId = jwtUtil.extractUserId(token);
            String email = jwtUtil.extractEmail(token);
            List<String> roles = jwtUtil.extractRoles(token);

            if (userId == null || userId.isEmpty() || email == null || email.isEmpty()) {
                log.warn("Invalid token claims for path: {} {}", method, path);
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            log.debug("Authenticated user: {} with roles: {}", email, roles);

            // Add user info to request headers for downstream services
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Id", userId)
                    .header("X-User-Email", email)
                    .header("X-User-Roles", String.join(",", roles != null ? roles : List.of()))
                    .build();

            // Check for admin-only endpoints
            if (isAdminEndpoint(path, method) && !hasAdminRole(roles)) {
                log.warn("Insufficient permissions for user {} to access {} {}", email, method, path);
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            // Continue with modified request
            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (Exception e) {
            log.error("Error validating JWT token for path: {} {}, error: {}", method, path, e.getMessage());
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    // Check if endpoint requires ADMIN role
    private boolean isAdminEndpoint(String path, String method) {
        // Write operations (POST, PUT, DELETE) on products and categories require ADMIN
        if ((path.startsWith("/api/products") || path.startsWith("/api/categories"))
                && (method.equals("POST") || method.equals("PUT") || method.equals("DELETE"))) {
            return true;
        }

        // User management requires ADMIN
        if (path.startsWith("/api/users") && (method.equals("DELETE") || method.equals("PUT"))) {
            return true;
        }

        // Order status updates require ADMIN
        if (path.startsWith("/api/orders") && (method.equals("PUT") || method.equals("DELETE"))) {
            return true;
        }

        // Payment operations require ADMIN/special privileges
        if (path.startsWith("/api/payments") && (method.equals("PUT") || method.equals("DELETE"))) {
            return true;
        }

        return false;
    }

    // Check if user has ADMIN role
    private boolean hasAdminRole(List<String> roles) {
        return roles != null && roles.stream()
                .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ADMIN"));
    }

    @Override
    public int getOrder() {
        return -100; // High priority - run before other filters
    }
}