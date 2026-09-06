package com.finpay.payment.client;

import com.finpay.payment.dto.NotificationRequest;
import com.finpay.payment.dto.NotificationResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class NotificationClient {

    private final WebClient.Builder webClientBuilder;

    public NotificationClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public NotificationResponse send(
            NotificationRequest request,
            String authorization) {

        return webClientBuilder
                .build()
                .post()
                .uri("http://notification-service/api/v1/notifications")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(NotificationResponse.class)
                .block();
    }
}