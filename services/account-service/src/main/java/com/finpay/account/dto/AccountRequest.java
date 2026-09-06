package com.finpay.account.dto;
import com.finpay.account.enums.AccountType;
import lombok.Data;

@Data
public class AccountRequest {

    private String customerId;

    private AccountType accountType;

    private String currency;
}
