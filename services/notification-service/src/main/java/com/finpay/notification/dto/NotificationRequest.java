package com.finpay.notification.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NotificationRequest {

    @NotBlank
    private String transactionId;

    @NotBlank
    private String recipient;

    @NotBlank
    private String message;
}