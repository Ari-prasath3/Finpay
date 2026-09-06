package com.finpay.auth.client.impl;

import com.finpay.auth.client.CustomerClient;
import com.finpay.auth.dto.customer.CustomerResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class CustomerClientImpl implements CustomerClient {

    private final WebClient webClient;

    @Value("${customer.service.base-url}")
    private String customerServiceUrl;

    public CustomerClientImpl(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    @Override
    public CustomerResponse getCustomerByCustomerId(String customerId) {

        return webClient
                .get()
                .uri(
                        customerServiceUrl +
                                "/api/v1/customers/customer-id/{customerId}",
                        customerId
                )
                .retrieve()
                .bodyToMono(CustomerResponse.class)
                .block();
    }
}