package com.finpay.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.finpay.payment.enums.SettlementStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SettlementResponse {

    private String transactionId;

    private SettlementStatus status;
    private String message;
}