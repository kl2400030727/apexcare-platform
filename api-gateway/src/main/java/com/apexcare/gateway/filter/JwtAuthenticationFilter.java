package com.apexcare.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String secret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 1. Skip auth for public endpoints (login/register)
        if (path.contains("/api/auth/")) {
            return chain.filter(exchange);
        }

        // 2. Check for Authorization header
        if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
            return onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Invalid Authorization Header Format", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);

        try {
            // 3. Validate the token
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String role = claims.get("role", String.class);
            String username = claims.getSubject();

            // ==========================================
            // 4. ROLE-BASED ACCESS CONTROL (RBAC) RULES
            // ==========================================

            // RULE A: Only DOCTOR can add Medical Notes
            if (path.startsWith("/api/appointments") && path.endsWith("/notes") && request.getMethod() == HttpMethod.PUT) {
                if (!"DOCTOR".equals(role)) {
                    return onError(exchange, "Access Denied: Only DOCTOR can add medical notes", HttpStatus.FORBIDDEN);
                }
            }

            // RULE B: Only ADMIN can DELETE records
            if (request.getMethod() == HttpMethod.DELETE && !"ADMIN".equals(role)) {
                return onError(exchange, "Access Denied: Only ADMIN can delete records", HttpStatus.FORBIDDEN);
            }

            // RULE C: Only ADMIN or RECEPTIONIST can create bills
            if (path.startsWith("/api/bills") && request.getMethod() == HttpMethod.POST) {
                if (!"ADMIN".equals(role) && !"RECEPTIONIST".equals(role)) {
                    return onError(exchange, "Access Denied: Only ADMIN or RECEPTIONIST can generate bills", HttpStatus.FORBIDDEN);
                }
            }

            // 5. Attach user info to headers for downstream services
            exchange.getRequest().mutate()
                    .header("X-User-Role", role)
                    .header("X-User-Name", username)
                    .build();

        } catch (Exception e) {
            return onError(exchange, "Invalid or Expired JWT Token", HttpStatus.UNAUTHORIZED);
        }

        // 6. Proceed to the microservice
        return chain.filter(exchange);
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        // You can optionally write the error message to the response body here
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}