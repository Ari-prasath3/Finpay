package com.finpay.settlement.service.impl;

import com.finpay.settlement.client.AccountClient;
import com.finpay.settlement.dto.*;
import com.finpay.settlement.service.SettlementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SettlementServiceImpl implements SettlementService {

    private static final Logger log =
            LoggerFactory.getLogger(SettlementServiceImpl.class);

    private final AccountClient accountClient;

    public SettlementServiceImpl(AccountClient accountClient) {
        this.accountClient = accountClient;
    }

    @Override
    public SettlementResponse settle(SettlementRequest request) {

        log.info("Settlement started for transaction {}",
                request.getTransactionId());

        DebitRequest debit = new DebitRequest();
        debit.setAccountNumber(request.getFromAccount());
        debit.setAmount(request.getAmount());

        accountClient.debit(debit);

        CreditRequest credit = new CreditRequest();
        credit.setAccountNumber(request.getToAccount());
        credit.setAmount(request.getAmount());

        accountClient.credit(credit);

        log.info("Settlement completed for {}",
                request.getTransactionId());

        return new SettlementResponse(
                request.getTransactionId(),
                "SUCCESS",
                "Settlement completed successfully"
        );
    }
}