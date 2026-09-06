package com.finpay.payment.client;

import org.springframework.http.HttpHeaders;
import com.finpay.payment.dto.SettlementRequest;
import com.finpay.payment.dto.SettlementResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class SettlementClient {

    private final WebClient.Builder webClientBuilder;

    public SettlementClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }
    public SettlementResponse settle(
            SettlementRequest request,
            String authorization) {

        return webClientBuilder
                .build()
                .post()
                .uri("http://settlement-service/api/v1/settlements")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(SettlementResponse.class)
                .block();
    }
}