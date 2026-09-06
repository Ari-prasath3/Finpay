package com.finpay.auth.dto.customer;


import lombok.Data;

@Data
public class CustomerRequest {

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

}