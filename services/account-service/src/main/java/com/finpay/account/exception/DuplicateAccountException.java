package com.finpay.account.exception;

public class DuplicateAccountException extends RuntimeException{

    public DuplicateAccountException(String message) {
        super(message);
    }
}
