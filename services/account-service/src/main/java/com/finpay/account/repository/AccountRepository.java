package com.finpay.account.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import com.finpay.account.entity.Account;

public interface AccountRepository extends  JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByCustomerId(String customerId);

    boolean existsByAccountNumber(String accountNumber);
}
