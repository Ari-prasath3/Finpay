package com.finpay.auth.dto.customer;


import lombok.Data;

@Data
public class CustomerResponse {


    private String customerId;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

}