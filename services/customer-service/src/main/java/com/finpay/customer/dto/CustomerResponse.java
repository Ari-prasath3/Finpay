package com.finpay.customer.dto;

import lombok.Data;

import java.time.LocalDateTime;


@Data
public class CustomerResponse {

    private Long id;
    private String customerId;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDateTime createdAt;
}
