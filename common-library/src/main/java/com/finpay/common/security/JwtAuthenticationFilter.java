package com.finpay.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    //    @Override
//    protected void doFilterInternal(
//            HttpServletRequest request,
//            HttpServletResponse response,
//            FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String authHeader =
//                request.getHeader(
//                        SecurityConstants.AUTHORIZATION_HEADER);
//
//        // No Authorization header
//        if (authHeader == null ||
//                !authHeader.startsWith(
//                        SecurityConstants.BEARER_PREFIX)) {
//
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        String token = authHeader.substring(
//                SecurityConstants.BEARER_PREFIX.length());
//
//        // Invalid access token
//        if (!jwtService.isAccessTokenValid(token)) {
//
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        try {
//
//            String customerId =
//                    jwtService.extractCustomerId(token);
//
//            String role =
//                    jwtService.extractRole(token);
//
//            if (customerId != null &&
//                    SecurityContextHolder
//                            .getContext()
//                            .getAuthentication() == null) {
//
//                SimpleGrantedAuthority authority =
//                        new SimpleGrantedAuthority(
//                                "ROLE_" + role);
//
//                UsernamePasswordAuthenticationToken authentication =
//                        new UsernamePasswordAuthenticationToken(
//                                customerId,
//                                null,
//                                List.of(authority));
//
//                SecurityContextHolder
//                        .getContext()
//                        .setAuthentication(authentication);
//            }
//
//        } catch (Exception ex) {
//
//            // Invalid JWT should not authenticate the request.
//            SecurityContextHolder.clearContext();
//        }
//
//        filterChain.doFilter(request, response);
//    }
//}
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("========== JWT FILTER ==========");
        System.out.println("Request: " + request.getMethod() + " " + request.getRequestURI());

        String authHeader =
                request.getHeader(SecurityConstants.AUTHORIZATION_HEADER);

        System.out.println("Authorization header exists: " + (authHeader != null));

        if (authHeader == null ||
                !authHeader.startsWith(SecurityConstants.BEARER_PREFIX)) {

            System.out.println("❌ No Bearer token");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(
                SecurityConstants.BEARER_PREFIX.length());

        System.out.println("Token received: " + !token.isBlank());

        boolean valid = jwtService.isAccessTokenValid(token);

        System.out.println("Access token valid: " + valid);

        if (!valid) {
            System.out.println("❌ ACCESS TOKEN INVALID");
            filterChain.doFilter(request, response);
            return;
        }

        try {

            String customerId =
                    jwtService.extractCustomerId(token);

            String role =
                    jwtService.extractRole(token);

            System.out.println("Customer ID: " + customerId);
            System.out.println("Role from JWT: " + role);

            SimpleGrantedAuthority authority =
                    new SimpleGrantedAuthority("ROLE_" + role);

            System.out.println("Authority created: " + authority.getAuthority());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            customerId,
                            null,
                            List.of(authority)
                    );

            SecurityContextHolder
                    .getContext()
                    .setAuthentication(authentication);

            System.out.println(
                    "Authentication set: " +
                            SecurityContextHolder
                                    .getContext()
                                    .getAuthentication()
            );

        } catch (Exception ex) {

            System.out.println("❌ JWT PROCESSING ERROR");
            ex.printStackTrace();

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}