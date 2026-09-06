package com.finpay.settlement.client;


import com.finpay.settlement.dto.CreditRequest;
import com.finpay.settlement.dto.DebitRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class AccountClient {

    private final WebClient.Builder webClientBuilder;

    public AccountClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public void debit(DebitRequest request) {

        webClientBuilder
                .build()
                .post()
                .uri("http://account-service/api/v1/accounts/debit")
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public void credit(CreditRequest request) {

        webClientBuilder
                .build()
                .post()
                .uri("http://account-service/api/v1/accounts/credit")
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}