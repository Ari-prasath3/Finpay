package com.finpay.customer.mapper;

import com.finpay.customer.entity.Customer;
import com.finpay.customer.dto.CustomerRequest;
import com.finpay.customer.dto.CustomerResponse;
import java.time.LocalDateTime;

public class CustomerMapper {

    public static Customer      toEntity(CustomerRequest request) {

        Customer customer =new Customer();

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setCreatedAt(LocalDateTime.now());
        return customer;
    }


    public static CustomerResponse toResponse(Customer customer) {

        CustomerResponse response =new CustomerResponse();


        response.setId(customer.getId());
        response.setCustomerId(customer.getCustomerId());
        response.setFirstName(customer.getFirstName());
        response.setLastName(customer.getLastName());
        response.setEmail(customer.getEmail());
        response.setCreatedAt(customer.getCreatedAt());
        return response;

    }
}
