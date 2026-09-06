package com.finpay.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String customerId;
    private String accessToken;
    private String refreshToken;
    private String TokenType;
}
