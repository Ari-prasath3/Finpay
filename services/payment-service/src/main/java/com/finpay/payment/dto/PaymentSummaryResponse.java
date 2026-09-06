package com.finpay.payment.dto;


import lombok.Data;

import java.math.BigDecimal;
@Data
public class PaymentSummaryResponse {

    private String transactionId;
    private BigDecimal amount;

}