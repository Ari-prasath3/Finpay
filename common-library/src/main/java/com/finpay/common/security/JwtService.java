package com.finpay.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

public class JwtService {

    private final String jwtSecret;

    public JwtService(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    private SecretKey getSigningKey() {

        return Keys.hmacShaKeyFor(
                jwtSecret.getBytes(StandardCharsets.UTF_8)
        );
    }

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

        return claimsResolver.apply(
                extractAllClaims(token)
        );
    }

    public String extractCustomerId(String token) {

        return extractClaim(
                token,
                Claims::getSubject
        );
    }

    public String extractRole(String token) {

        return extractClaim(
                token,
                claims -> claims.get(
                        SecurityConstants.CLAIM_ROLE,
                        String.class
                )
        );
    }

    public String extractTokenType(String token) {

        return extractClaim(
                token,
                claims -> claims.get(
                        SecurityConstants.CLAIM_TYPE,
                        String.class
                )
        );
    }

//    public boolean isAccessTokenValid(String token) {
//
//        try {
//
//            Claims claims = extractAllClaims(token);
//
//            return SecurityConstants.ACCESS_TOKEN.equals(
//                    claims.get(
//                            SecurityConstants.CLAIM_TYPE,
//                            String.class
//                    )
//            )
//                    && claims.getExpiration()
//                    .after(new Date());
//
//        } catch (Exception ex) {
//
//            return false;
//        }
//    }
public boolean isAccessTokenValid(String token) {

    try {

        Claims claims = extractAllClaims(token);

        String type = claims.get(
                SecurityConstants.CLAIM_TYPE,
                String.class
        );

        Date expiration = claims.getExpiration();

        System.out.println("========== JWT VALIDATION ==========");
        System.out.println("Token type      = " + type);
        System.out.println("Expected type   = " + SecurityConstants.ACCESS_TOKEN);
        System.out.println("Expiration      = " + expiration);
        System.out.println("Current time    = " + new Date());
        System.out.println("Not expired     = " + expiration.after(new Date()));
        System.out.println("====================================");

        return SecurityConstants.ACCESS_TOKEN.equals(type)
                && expiration.after(new Date());

    } catch (Exception ex) {

        System.out.println("========== JWT VALIDATION ERROR ==========");
        ex.printStackTrace();
        System.out.println("==========================================");

        return false;
    }
}
    @PostConstruct
    public void printJwtSecretInfo() {
        System.out.println(
                "COMMON JWT SECRET LENGTH = " + jwtSecret.length()
        );
        System.out.println(
                "COMMON JWT SECRET HASH = " + jwtSecret.hashCode()
        );
    }
}