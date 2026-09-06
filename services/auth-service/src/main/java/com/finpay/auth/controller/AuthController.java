package com.finpay.auth.controller;


import com.finpay.auth.dto.request.RefreshTokenRequest;
import com.finpay.auth.dto.request.RegisterRequest;
import com.finpay.auth.dto.response.RefreshTokenResponse;
import com.finpay.auth.dto.response.RegisterResponse;
import com.finpay.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.finpay.auth.dto.request.LoginRequest;
import com.finpay.auth.dto.response.LoginResponse;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(

            @Valid
            @RequestBody LoginRequest request) {
        System.out.println("LOGIN CONTROLLER HIT");

        return ResponseEntity.ok(

                authService.login(request)
        );
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<RefreshTokenResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request){
        RefreshTokenResponse response=authService.refreshToken(request);

        return ResponseEntity.ok(response);
    }

}