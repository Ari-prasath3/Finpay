package com.finpay.auth.dto.response;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterResponse {

    private String customerId;
    private String email;
    private String message;

}