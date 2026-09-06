package com.finpay.apigateway.security;

import com.finpay.common.security.JwtService;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class GatewayJwtAuthenticationFilter implements WebFilter {

    private final JwtService jwtService;

    public GatewayJwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            WebFilterChain chain) {

        String path = exchange.getRequest()
                .getURI()
                .getPath();

        System.out.println("=================================");
        System.out.println("GATEWAY JWT FILTER HIT");
        System.out.println("PATH = " + path);

        // Public APIs
        if (path.equals("/api/v1/auth/register")
                || path.equals("/api/v1/auth/login")
                || path.equals("/api/v1/auth/refresh-token")) {

            System.out.println("PUBLIC AUTH API");
            System.out.println("=================================");

            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        System.out.println("AUTHORIZATION HEADER = " + authHeader);

        if (authHeader == null) {

            System.out.println("ERROR: AUTHORIZATION HEADER IS NULL");
            System.out.println("=================================");

            return chain.filter(exchange);
        }

        if (!authHeader.startsWith("Bearer ")) {

            System.out.println("ERROR: HEADER DOES NOT START WITH BEARER");
            System.out.println("=================================");

            return chain.filter(exchange);
        }

        String token = authHeader.substring(7);

        System.out.println("TOKEN RECEIVED = " + token);

        boolean valid = jwtService.isAccessTokenValid(token);

        System.out.println("TOKEN VALID = " + valid);

        if (!valid) {

            System.out.println("ERROR: ACCESS TOKEN INVALID");
            System.out.println("=================================");

            return chain.filter(exchange);
        }

        try {

            String customerId =
                    jwtService.extractCustomerId(token);

            String role =
                    jwtService.extractRole(token);

            String tokenType =
                    jwtService.extractTokenType(token);

            System.out.println("CUSTOMER ID = " + customerId);
            System.out.println("ROLE = " + role);
            System.out.println("TOKEN TYPE = " + tokenType);

            if (customerId == null) {

                System.out.println("ERROR: CUSTOMER ID NULL");
                return chain.filter(exchange);
            }

            if (role == null) {

                System.out.println("ERROR: ROLE NULL");
                return chain.filter(exchange);
            }

            SimpleGrantedAuthority authority =
                    new SimpleGrantedAuthority("ROLE_" + role);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            customerId,
                            null,
                            List.of(authority)
                    );

            System.out.println("AUTHENTICATION CREATED");
            System.out.println(
                    "AUTHORITIES = " +
                            authentication.getAuthorities()
            );

            return chain.filter(exchange)
                    .contextWrite(
                            ReactiveSecurityContextHolder
                                    .withAuthentication(authentication)
                    );

        } catch (Exception ex) {

            System.out.println("JWT PROCESSING ERROR:");
            ex.printStackTrace();

            return chain.filter(exchange);
        }
    }
}