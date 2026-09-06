package com.finpay.auth.security;

import com.finpay.auth.enums.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /*
     * ==========================================================
     * ACCESS TOKEN
     * ==========================================================
     */

    public String generateAccessToken(String customerId, String role) {

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("type", TokenType.ACCESS.name());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(customerId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /*
     * ==========================================================
     * REFRESH TOKEN
     * ==========================================================
     */
    @PostConstruct
    public void printJwtSecretInfo() {
        System.out.println(
                "AUTH JWT SECRET LENGTH = " + jwtSecret.length()
        );
        System.out.println(
                "AUTH JWT SECRET HASH = " + jwtSecret.hashCode()
        );
    }

    public String generateRefreshToken(String customerId) {

        Map<String, Object> claims = new HashMap<>();
        claims.put("type",TokenType.REFRESH.name());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(customerId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /*
     * ==========================================================
     * COMMON METHODS
     * ==========================================================
     */

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T extractClaim(
            String token,
            Function<Claims, T> claimsResolver) {

        return claimsResolver.apply(extractAllClaims(token));
    }

    /*
     * ==========================================================
     * EXTRACTORS
     * ==========================================================
     */

    public String extractCustomerId(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractRole(String token) {
        return extractClaim(token,
                claims -> claims.get("role", String.class));
    }

    public String extractTokenType(String token) {
        return extractClaim(token,
                claims -> claims.get("type", String.class));
    }

    /*
     * ==========================================================
     * VALIDATION
     * ==========================================================
     */

    public boolean isAccessTokenValid(String token) {
        return isTokenValid(token, TokenType.ACCESS.name());
    }

    public boolean isRefreshTokenValid(String token) {
        return isTokenValid(token, TokenType.REFRESH.name());
    }

    private boolean isTokenValid(
            String token,
            String expectedType) {

        try {

            Claims claims = extractAllClaims(token);

            return expectedType.equals(
                    claims.get("type", String.class))
                    &&
                    claims.getExpiration().after(new Date());

        } catch (Exception ex) {
            return false;
        }
    }
}