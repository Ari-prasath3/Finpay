package com.finpay.settlement.dto;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreditRequest {

    private String accountNumber;

    private BigDecimal amount;
}