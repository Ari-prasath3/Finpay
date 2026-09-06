package com.finpay.payment.dto;


import lombok.Data;

@Data
public class NotificationRequest {


    private String transactionId;

    private String recipient;

    private String message;
}
