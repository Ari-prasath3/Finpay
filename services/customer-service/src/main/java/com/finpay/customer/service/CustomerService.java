package com.finpay.customer.service;

import java.util.List;
import com.finpay.customer.dto.CustomerRequest;
import com.finpay.customer.dto.CustomerResponse;
public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);
    CustomerResponse getCustomerById(Long id);
    List<CustomerResponse> getAllCustomers();
    CustomerResponse  getCustomerByCustomerId(String customerId);

    CustomerResponse updateCustomer(Long id, CustomerRequest request);

    void deleteCustomer(Long id);
}
