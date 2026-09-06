package com.finpay.account.service;
import java.util.List;
import com.finpay.account.dto.AccountRequest;
import com.finpay.account.dto.AccountResponse;
import com.finpay.account.dto.AccountSummaryResponse;
import com.finpay.account.dto.UpdateAccountRequest;
import com.finpay.account.dto.DebitRequest;
import com.finpay.account.dto.CreditRequest;


public interface AccountService {

    AccountResponse createAccount(AccountRequest request);

    AccountResponse getAccount(Long id);

    List<AccountSummaryResponse> getCustomerAccounts(String customerId);

    List<AccountResponse> getAllAccounts();

    AccountResponse updateAccount(Long id, UpdateAccountRequest request);

    void deleteAccount(Long id);

    void debit(DebitRequest request);

    void credit(CreditRequest request);
}
