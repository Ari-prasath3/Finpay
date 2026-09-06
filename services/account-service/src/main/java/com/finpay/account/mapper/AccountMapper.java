package com.finpay.account.mapper;

import lombok.extern.slf4j.Slf4j;
import com.finpay.account.dto.AccountRequest;
import com.finpay.account.dto.AccountResponse;
import com.finpay.account.dto.AccountSummaryResponse;
import com.finpay.account.entity.Account;
import com.finpay.account.enums.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountMapper {

    private AccountMapper() {
    }

    public static Account toEntity(AccountRequest request) {

        Account account = new Account();

        account.setCustomerId(request.getCustomerId());

        account.setAccountType(request.getAccountType());

        account.setCurrency(request.getCurrency());


        return account;
    }

    public static AccountResponse toResponse(Account account) {

        AccountResponse response = new AccountResponse();

        response.setId(account.getId());

        response.setAccountNumber(account.getAccountNumber());

        response.setCustomerId(account.getCustomerId());

        response.setAccountType(account.getAccountType());

        response.setBalance(account.getBalance());

        response.setCurrency(account.getCurrency());

        response.setStatus(account.getStatus());

        return response;
    }

    public static AccountSummaryResponse toSummary(Account account) {

        AccountSummaryResponse summary = new AccountSummaryResponse();

        summary.setAccountNumber(account.getAccountNumber());

        summary.setBalance(account.getBalance());
        summary.setAccountType(account.getAccountType());


        return summary;
    }

    private static String generateAccountNumber() {

        return "ACC" + System.currentTimeMillis();

    }

}