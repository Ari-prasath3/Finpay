package com.finpay.settlement.dto;


import java.math.BigDecimal;
import lombok.Data;

@Data
public class SettlementRequest {

    private String transactionId;

    private String fromAccount;

    private String toAccount;

    private BigDecimal amount;
}
