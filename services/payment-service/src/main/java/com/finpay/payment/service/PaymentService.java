package com.finpay.payment.service;


import com.finpay.payment.dto.PaymentRequest;
import com.finpay.payment.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse createPayment(
            PaymentRequest request,
            String authorization);
}