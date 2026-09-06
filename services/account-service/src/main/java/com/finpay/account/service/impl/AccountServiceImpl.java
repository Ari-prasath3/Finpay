package com.finpay.account.service.impl;

import com.finpay.account.client.CustomerClient;
import com.finpay.account.dto.AccountRequest;
import com.finpay.account.dto.AccountResponse;
import com.finpay.account.dto.AccountSummaryResponse;
import com.finpay.account.dto.CustomerResponse;
import com.finpay.account.dto.UpdateAccountRequest;
import com.finpay.account.entity.Account;
import com.finpay.account.enums.AccountStatus;
import com.finpay.account.exception.AccountNotFoundException;
import com.finpay.account.exception.DuplicateAccountException;
import com.finpay.account.mapper.AccountMapper;
import com.finpay.account.repository.AccountRepository;
import com.finpay.account.service.AccountService;
import com.finpay.account.util.AccountNumberGenerator;
import org.springframework.stereotype.Service;
import com.finpay.account.dto.DebitRequest;
import com.finpay.account.dto.CreditRequest;
import com.finpay.account.exception.InsufficientBalanceException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {


    private static final Logger log =
            LoggerFactory.getLogger(AccountServiceImpl.class);

    private final AccountRepository accountRepository;
    private final CustomerClient customerClient;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountServiceImpl(AccountRepository accountRepository,
                              CustomerClient customerClient,
                              AccountNumberGenerator accountNumberGenerator) {

        this.accountRepository = accountRepository;
        this.customerClient = customerClient;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Override
    public AccountResponse createAccount(AccountRequest request) {

        log.info("Creating account for customerId={}", request.getCustomerId());

        // Validate customer exists
//        customerClient.getCustomerById(request.getCustomerId());
        log.info("step 1");
         Account account = AccountMapper.toEntity(request);

        log.info("step 2");

        account.setAccountNumber(accountNumberGenerator.generate());

        log.info("Generated account number={}",account.getAccountNumber());

        if (accountRepository.existsByAccountNumber(account.getAccountNumber())) {

            log.error("Duplicate account number generated={}",
                    account.getAccountNumber());

            throw new DuplicateAccountException(
                    "Account number already exists.");
        }

        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());

        Account savedAccount = accountRepository.save(account);

        log.info(
                "Account created successfully. id={}, accountNumber={}",
                savedAccount.getId(),
                savedAccount.getAccountNumber());

        return AccountMapper.toResponse(savedAccount);
    }

    @Override
    public AccountResponse getAccount(Long id) {

        log.info("Fetching account id={}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> {

                    log.error("Account not found id={}", id);

                    return new AccountNotFoundException(
                            "Account not found with id : " + id);
                });

        log.info("Account fetched successfully id={}", id);

        return AccountMapper.toResponse(account);
    }

    @Override
    public List<AccountResponse> getAllAccounts() {

        log.info("Fetching all accounts");

        List<AccountResponse> accounts = accountRepository.findAll()
                .stream()
                .map(AccountMapper::toResponse)
                .collect(Collectors.toList());

        log.info("Total accounts found={}", accounts.size());

        return accounts;
    }

    @Override
    public List<AccountSummaryResponse> getCustomerAccounts(String customerId) {

        log.info("Fetching accounts for customerId={}", customerId);

        List<AccountSummaryResponse> accounts = accountRepository
                .findByCustomerId(customerId)
                .stream()
                .map(AccountMapper::toSummary)
                .collect(Collectors.toList());

        log.info("Customer {} has {} account(s)",
                customerId,
                accounts.size());

        return accounts;
    }

    @Override
    public AccountResponse updateAccount(Long id,
                                         UpdateAccountRequest request) {

        log.info("Updating account id={}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> {

                    log.error("Account not found id={}", id);

                    return new AccountNotFoundException(
                            "Account not found with id : " + id);
                });

        account.setCurrency(request.getCurrency());
        account.setStatus(request.getStatus());
        account.setUpdatedAt(LocalDateTime.now());

        Account updatedAccount = accountRepository.save(account);

        log.info("Account updated successfully id={}", id);

        return AccountMapper.toResponse(updatedAccount);
    }

    @Override
    public void deleteAccount(Long id) {

        log.info("Closing account id={}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> {

                    log.error("Account not found id={}", id);

                    return new AccountNotFoundException(
                            "Account not found with id : " + id);
                });

        account.setStatus(AccountStatus.CLOSED);
        account.setUpdatedAt(LocalDateTime.now());

        accountRepository.save(account);

        log.info("Account closed successfully id={}", id);
    }


    @Override
    public void debit(DebitRequest request) {

        log.info("Debit request received for account {}",
                request.getAccountNumber());

        Account account = accountRepository
                .findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found"));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active");
        }

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient account balance");
        }

        account.setBalance(
                account.getBalance().subtract(request.getAmount()));

        account.setUpdatedAt(LocalDateTime.now());

        accountRepository.save(account);

        log.info("Amount {} debited from account {}",
                request.getAmount(),
                request.getAccountNumber());
    }

    @Override
    public void credit(CreditRequest request) {

        log.info("Credit request received for account {}",
                request.getAccountNumber());

        Account account = accountRepository
                .findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found"));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }

        account.setBalance(
                account.getBalance().add(request.getAmount()));

        account.setUpdatedAt(LocalDateTime.now());

        accountRepository.save(account);

        log.info("Amount {} credited to account {}",
                request.getAmount(),
                request.getAccountNumber());
    }
}