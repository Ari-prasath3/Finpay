package com.finpay.account.service.impl;

import com.finpay.account.dto.AccountRequest;
import com.finpay.account.dto.AccountResponse;
import com.finpay.account.entity.Account;
import com.finpay.account.enums.AccountStatus;
import com.finpay.account.enums.AccountType;
import com.finpay.account.exception.AccountNotFoundException;
import com.finpay.account.exception.DuplicateAccountException;
import com.finpay.account.repository.AccountRepository;
import com.finpay.account.util.AccountNumberGenerator;
import com.finpay.account.client.CustomerClient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerClient customerClient;

    @Mock
    private AccountNumberGenerator accountNumberGenerator;

    @InjectMocks
    private AccountServiceImpl accountService;


    // ============================================================
    // CREATE ACCOUNT
    // ============================================================

    @Test
    void createAccount_success() {

        // Arrange
        AccountRequest request = new AccountRequest();

        request.setCustomerId("CUS000001");
        request.setAccountType(AccountType.SAVINGS);
        request.setCurrency("INR");


        Account savedAccount = new Account();

        savedAccount.setId(1L);
        savedAccount.setAccountNumber("FIN250000000001");
        savedAccount.setCustomerId("CUS000001");
        savedAccount.setAccountType(AccountType.SAVINGS);
        savedAccount.setCurrency("INR");
        savedAccount.setBalance(BigDecimal.ZERO);
        savedAccount.setStatus(AccountStatus.ACTIVE);
        savedAccount.setCreatedAt(LocalDateTime.now());
        savedAccount.setUpdatedAt(LocalDateTime.now());


        when(accountNumberGenerator.generate())
                .thenReturn("FIN250000000001");

        when(accountRepository.existsByAccountNumber(
                "FIN250000000001"))
                .thenReturn(false);

        when(accountRepository.save(any(Account.class)))
                .thenReturn(savedAccount);


        // Act
        AccountResponse response =
                accountService.createAccount(request);


        // Assert
        assertNotNull(response);

        assertEquals(
                1L,
                response.getId());

        assertEquals(
                "FIN250000000001",
                response.getAccountNumber());

        assertEquals(
                AccountType.SAVINGS,
                response.getAccountType());

        assertEquals(
                "INR",
                response.getCurrency());


        // Verify
        verify(accountNumberGenerator)
                .generate();

        verify(accountRepository)
                .existsByAccountNumber(
                        "FIN250000000001");

        verify(accountRepository)
                .save(any(Account.class));

        // CustomerClient is NOT called
        // because validation is currently commented
        verifyNoInteractions(customerClient);
    }


    @Test
    void createAccount_duplicateAccountNumber() {

        // Arrange
        AccountRequest request = new AccountRequest();

        request.setCustomerId("CUS000001");
        request.setAccountType(AccountType.SAVINGS);
        request.setCurrency("INR");


        when(accountNumberGenerator.generate())
                .thenReturn("FIN250000000001");

        when(accountRepository.existsByAccountNumber(
                "FIN250000000001"))
                .thenReturn(true);


        // Act + Assert
        assertThrows(
                DuplicateAccountException.class,
                () -> accountService.createAccount(request)
        );


        // Verify
        verify(accountNumberGenerator)
                .generate();

        verify(accountRepository)
                .existsByAccountNumber(
                        "FIN250000000001");

        verify(accountRepository, never())
                .save(any(Account.class));

        verifyNoInteractions(customerClient);
    }


    // ============================================================
    // GET ACCOUNT
    // ============================================================

    @Test
    void getAccount_success() {

        // Arrange
        Account account = new Account();

        account.setId(1L);
        account.setAccountNumber(
                "FIN250000000001");

        account.setCustomerId(
                "CUS000001");

        account.setAccountType(
                AccountType.SAVINGS);

        account.setCurrency("INR");

        account.setBalance(
                BigDecimal.ZERO);

        account.setStatus(
                AccountStatus.ACTIVE);


        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));


        // Act
        AccountResponse response =
                accountService.getAccount(1L);


        // Assert
        assertNotNull(response);

        assertEquals(
                1L,
                response.getId());

        assertEquals(
                "FIN250000000001",
                response.getAccountNumber());


        verify(accountRepository)
                .findById(1L);
    }


    @Test
    void getAccount_notFound() {

        // Arrange
        when(accountRepository.findById(1L))
                .thenReturn(Optional.empty());


        // Act + Assert
        assertThrows(
                AccountNotFoundException.class,
                () -> accountService.getAccount(1L)
        );


        verify(accountRepository)
                .findById(1L);
    }


    // ============================================================
    // GET ALL ACCOUNTS
    // ============================================================

    @Test
    void getAllAccounts_success() {

        // Arrange
        Account account1 = new Account();
        account1.setId(1L);

        Account account2 = new Account();
        account2.setId(2L);


        when(accountRepository.findAll())
                .thenReturn(
                        List.of(account1, account2)
                );


        // Act
        List<AccountResponse> accounts =
                accountService.getAllAccounts();


        // Assert
        assertNotNull(accounts);

        assertEquals(
                2,
                accounts.size());


        verify(accountRepository)
                .findAll();
    }


    // ============================================================
    // GET CUSTOMER ACCOUNTS
    // ============================================================

    @Test
    void getCustomerAccounts_success() {

        // Arrange
        String customerId = "CUS000001";


        Account account1 = new Account();

        account1.setId(1L);
        account1.setAccountNumber(
                "FIN250000000001");
        account1.setCustomerId(
                customerId);
        account1.setAccountType(
                AccountType.SAVINGS);
        account1.setCurrency("INR");
        account1.setBalance(
                BigDecimal.ZERO);
        account1.setStatus(
                AccountStatus.ACTIVE);


        Account account2 = new Account();

        account2.setId(2L);
        account2.setAccountNumber(
                "FIN250000000002");
        account2.setCustomerId(
                customerId);
        account2.setAccountType(
                AccountType.CURRENT);
        account2.setCurrency("INR");
        account2.setBalance(
                BigDecimal.ZERO);
        account2.setStatus(
                AccountStatus.ACTIVE);


        when(accountRepository.findByCustomerId(
                customerId))
                .thenReturn(
                        List.of(account1, account2)
                );


        // Act
        var accounts =
                accountService.getCustomerAccounts(
                        customerId);


        // Assert
        assertNotNull(accounts);

        assertEquals(
                2,
                accounts.size());


        verify(accountRepository)
                .findByCustomerId(customerId);
    }


    @Test
    void getCustomerAccounts_noAccounts() {

        // Arrange
        String customerId = "CUS000001";


        when(accountRepository.findByCustomerId(
                customerId))
                .thenReturn(List.of());


        // Act
        var accounts =
                accountService.getCustomerAccounts(
                        customerId);


        // Assert
        assertNotNull(accounts);

        assertTrue(accounts.isEmpty());


        verify(accountRepository)
                .findByCustomerId(customerId);
    }


    // ============================================================
    // DELETE ACCOUNT
    // ============================================================

    @Test
    void deleteAccount_success() {

        // Arrange
        Account account = new Account();

        account.setId(1L);
        account.setStatus(
                AccountStatus.ACTIVE);


        when(accountRepository.findById(1L))
                .thenReturn(
                        Optional.of(account)
                );


        // Act
        accountService.deleteAccount(1L);


        // Assert
        assertEquals(
                AccountStatus.CLOSED,
                account.getStatus());


        verify(accountRepository)
                .findById(1L);

        verify(accountRepository)
                .save(account);
    }


    @Test
    void deleteAccount_notFound() {

        // Arrange
        when(accountRepository.findById(1L))
                .thenReturn(Optional.empty());


        // Act + Assert
        assertThrows(
                AccountNotFoundException.class,
                () -> accountService.deleteAccount(1L)
        );


        verify(accountRepository)
                .findById(1L);

        verify(accountRepository, never())
                .save(any(Account.class));
    }
}