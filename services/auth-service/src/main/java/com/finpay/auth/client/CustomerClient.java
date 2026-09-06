package com.finpay.auth.client;
import com.finpay.auth.dto.customer.CustomerRequest;
import com.finpay.auth.dto.customer.CustomerResponse;
public interface CustomerClient {

    CustomerResponse getCustomerByCustomerId(String customerId);
}
