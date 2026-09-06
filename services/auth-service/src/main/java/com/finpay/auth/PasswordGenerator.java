package com.finpay.auth;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = "adminAri@123";

        String hash = encoder.encode(password);

        System.out.println("=================================");
        System.out.println("BCrypt Password Hash:");
        System.out.println(hash);
        System.out.println("=================================");
    }
}