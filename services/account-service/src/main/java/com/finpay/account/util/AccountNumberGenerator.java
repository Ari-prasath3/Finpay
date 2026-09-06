package com.finpay.account.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Year;

@Component
public class AccountNumberGenerator {

    private final JdbcTemplate jdbcTemplate;

    public AccountNumberGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String generate() {

        Long sequence = jdbcTemplate.queryForObject(
                "SELECT nextval('account_number_seq')",
                Long.class);

        System.out.println("Sequence = " + sequence);

        String year = String.valueOf(Year.now().getValue()).substring(2);

        String accountNumber = String.format("FIN%s%010d", year, sequence);

        System.out.println("Generated = " + accountNumber);

        return accountNumber;
    }
}