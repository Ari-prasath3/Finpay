package com.finpay.account.client;

import com.finpay.account.dto.CustomerResponse;
import com.finpay.account.exception.CustomerNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class CustomerClient {

    private final WebClient.Builder webClientBuilder;

    public CustomerClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public CustomerResponse getCustomerById(String customerId) {

        return webClientBuilder
                .build()
                .get()
                .uri("http://customer-service/api/v1/customers/customer-id/{customerId}", customerId)
                .retrieve()
                .onStatus(
                        status -> status == HttpStatus.NOT_FOUND,
                        response -> {
                            throw new CustomerNotFoundException(
                                    "Customer not found with id : " + customerId);
                        }
                )
                .bodyToMono(CustomerResponse.class)
                .block();
    }
}