package com.finpay.account.dto;

import java.math.BigDecimal;
import com.finpay.account.enums.AccountStatus;
import com.finpay.account.enums.AccountType;
import lombok.Data;


@Data
public class AccountResponse {

    private Long id;

    private String accountNumber;

    private  String customerId;

    private AccountType accountType;

    private BigDecimal balance;

    private String currency;

    private AccountStatus status;
}
