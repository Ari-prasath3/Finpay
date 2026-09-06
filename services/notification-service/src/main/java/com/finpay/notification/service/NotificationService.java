package com.finpay.notification.service;

import com.finpay.notification.dto.NotificationRequest;
import com.finpay.notification.dto.NotificationResponse;

public interface NotificationService {
    NotificationResponse send(NotificationRequest notificationRequest);
}
