package com.finpay.notification.service.impl;


import com.finpay.notification.dto.NotificationRequest;
import com.finpay.notification.dto.NotificationResponse;
import com.finpay.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Override
    public NotificationResponse send(NotificationRequest request) {

        log.info("Sending notification");

        log.info("Transaction Id : {}", request.getTransactionId());
        log.info("Recipient      : {}", request.getRecipient());
        log.info("Message        : {}", request.getMessage());

        log.info("Notification sent successfully.");

        return new NotificationResponse(
                request.getTransactionId(),
                "SUCCESS",
                "Notification sent successfully."
        );
    }
}