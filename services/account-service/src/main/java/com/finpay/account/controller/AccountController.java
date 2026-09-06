
package com.finpay.account.controller;

import com.finpay.account.dto.AccountRequest;
import com.finpay.account.dto.AccountResponse;
import com.finpay.account.dto.AccountSummaryResponse;
import com.finpay.account.dto.UpdateAccountRequest;
import com.finpay.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import com.finpay.account.dto.CreditRequest;
import com.finpay.account.dto.DebitRequest;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @RequestBody AccountRequest request) {

        AccountResponse response = accountService.createAccount(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(
            @PathVariable Long id) {

        return ResponseEntity.ok(accountService.getAccount(id));
    }


    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {

        return ResponseEntity.ok(accountService.getAllAccounts());
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AccountSummaryResponse>> getCustomerAccounts(
            @PathVariable String customerId) {

        return ResponseEntity.ok(
                accountService.getCustomerAccounts(customerId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable Long id,
            @RequestBody UpdateAccountRequest request) {

        return ResponseEntity.ok(
                accountService.updateAccount(id, request));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccount(
            @PathVariable Long id) {

        accountService.deleteAccount(id);

        return ResponseEntity.ok("Account closed successfully");
    }



    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/debit")
    public ResponseEntity<Void> debit(
            @Valid @RequestBody DebitRequest request) {

        accountService.debit(request);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/credit") 
    public ResponseEntity<Void> credit(
            @Valid @RequestBody CreditRequest request) {

        accountService.credit(request);

        return ResponseEntity.ok().build();
    }
}
