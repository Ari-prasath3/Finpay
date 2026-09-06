package com.finpay.settlement.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SettlementResponse {

    private String transactionId;

    private String status;

    private String message;
}
