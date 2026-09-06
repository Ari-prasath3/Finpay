package com.finpay.account.config;

import com.finpay.common.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class JwtConfig {

        @Bean
        public JwtService jwtService(
                @Value("${jwt.secret}") String secret) {

            System.out.println(
                    "ACCOUNT JWT SECRET LENGTH = " + secret.length());

            System.out.println(
                    "ACCOUNT JWT SECRET HASH = " + secret.hashCode());

            return new JwtService(secret);
        }

}

