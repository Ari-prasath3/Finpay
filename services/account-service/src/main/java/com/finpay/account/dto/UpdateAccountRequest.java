package com.finpay.account.dto;

import com.finpay.account.enums.AccountStatus;
import lombok.Data;

@Data
public class UpdateAccountRequest {

    private String currency;

    private AccountStatus status;
}
