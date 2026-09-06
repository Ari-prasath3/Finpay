package com.finpay.payment.service.impl;

import com.finpay.payment.client.NotificationClient;
import com.finpay.payment.client.SettlementClient;
import com.finpay.payment.dto.NotificationRequest;
import com.finpay.payment.dto.NotificationResponse;
import com.finpay.payment.dto.PaymentRequest;
import com.finpay.payment.dto.PaymentResponse;
import com.finpay.payment.dto.SettlementRequest;
import com.finpay.payment.dto.SettlementResponse;
import com.finpay.payment.entity.Payment;
import com.finpay.payment.enums.PaymentStatus;
import com.finpay.payment.enums.SettlementStatus;
import com.finpay.payment.exception.SettlementFailedException;
import com.finpay.payment.mapper.PaymentMapper;
import com.finpay.payment.repository.PaymentRepository;
import com.finpay.payment.service.PaymentService;
import com.finpay.payment.util.TransactionIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final TransactionIdGenerator transactionIdGenerator;
    private final SettlementClient settlementClient;
    private final NotificationClient notificationClient;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            TransactionIdGenerator transactionIdGenerator,
            SettlementClient settlementClient,
            NotificationClient notificationClient) {

        this.paymentRepository = paymentRepository;
        this.transactionIdGenerator = transactionIdGenerator;
        this.settlementClient = settlementClient;
        this.notificationClient = notificationClient;
    }

    @Override
    public PaymentResponse createPayment(
            PaymentRequest request,
            String authorization) {

        log.info("Payment initiated from {} to {}",
                request.getFromAccount(),
                request.getToAccount());

        Payment payment = PaymentMapper.toEntity(request);

        payment.setTransactionId(transactionIdGenerator.generate());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        try {

            // ============================
            // SETTLEMENT
            // ============================

            SettlementRequest settlementRequest =
                    new SettlementRequest();

            settlementRequest.setTransactionId(
                    payment.getTransactionId());

            settlementRequest.setFromAccount(
                    payment.getFromAccount());

            settlementRequest.setToAccount(
                    payment.getToAccount());

            settlementRequest.setAmount(
                    payment.getAmount());

            SettlementResponse settlementResponse =
                    settlementClient.settle(
                            settlementRequest,
                            authorization);

            if (settlementResponse.getStatus()
                    == SettlementStatus.SUCCESS) {

                payment.setStatus(PaymentStatus.SUCCESS);

                // ============================
                // NOTIFICATION
                // ============================

                NotificationRequest notificationRequest =
                        new NotificationRequest();

                notificationRequest.setTransactionId(
                        payment.getTransactionId());

                notificationRequest.setRecipient(
                        "customer@example.com");

                notificationRequest.setMessage(
                        "Payment of "
                                + payment.getAmount()
                                + " "
                                + payment.getCurrency()
                                + " completed successfully.");

                NotificationResponse notificationResponse =
                        notificationClient.send(
                                notificationRequest,
                                authorization);

                log.info(
                        "Notification sent with status: {}",
                        notificationResponse.getStatus());

                log.info(
                        "Payment {} completed successfully",
                        payment.getTransactionId());

            } else {

                payment.setStatus(PaymentStatus.FAILED);

                throw new SettlementFailedException(
                        settlementResponse.getMessage());
            }

        } catch (Exception ex) {

            payment.setStatus(PaymentStatus.FAILED);

            log.error(
                    "Payment {} failed. Reason: {}",
                    payment.getTransactionId(),
                    ex.getMessage(),
                    ex);

            throw ex;

        } finally {

            paymentRepository.save(payment);
        }

        return PaymentMapper.toResponse(payment);
    }
}
