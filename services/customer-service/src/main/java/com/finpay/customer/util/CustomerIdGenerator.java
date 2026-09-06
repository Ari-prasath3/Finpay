package com.finpay.customer.util;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;


@Component
public class CustomerIdGenerator {
    private final JdbcTemplate jdbcTemplate;


    public CustomerIdGenerator(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }
    public String generate(){
        Long sequence = jdbcTemplate.queryForObject(
                "SELECT nextval('customer_sequence')",
                Long.class);
        return  String.format("CUS%06d", sequence);
    }


}
