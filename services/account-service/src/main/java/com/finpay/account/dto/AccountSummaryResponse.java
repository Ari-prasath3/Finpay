package com.finpay.account.dto;

import lombok.Data;

import java.math.BigDecimal;
import com.finpay.account.enums.AccountType;

@Data
public class AccountSummaryResponse {


    private String accountNumber;
    private AccountType accountType;

    private BigDecimal balance;
}
