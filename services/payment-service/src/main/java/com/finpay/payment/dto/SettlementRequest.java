package com.finpay.payment.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementRequest {

    private String transactionId;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
}