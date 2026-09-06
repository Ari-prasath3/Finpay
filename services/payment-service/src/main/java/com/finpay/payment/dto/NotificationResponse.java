package com.finpay.payment.dto;


import lombok.Data;

@Data
public class NotificationResponse {


    private  String transactionId;

    private  String status;

    private  String message;

}
