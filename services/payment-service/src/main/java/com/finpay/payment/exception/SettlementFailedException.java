package com.finpay.payment.exception;

public class SettlementFailedException extends  RuntimeException{
    public SettlementFailedException(String message) {
        super(message);
    }
}
