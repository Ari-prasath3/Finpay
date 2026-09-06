package com.finpay.payment.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class TransactionIdGenerator {

    private final JdbcTemplate jdbcTemplate;

    public TransactionIdGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String generate() {

        Long sequence = jdbcTemplate.queryForObject(
                "SELECT nextval('transaction_sequence')",
                Long.class);

        return String.format("TXN25%010d", sequence);
    }
}