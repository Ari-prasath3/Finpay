package com.finpay.settlement.service;

import com.finpay.settlement.dto.SettlementRequest;
import com.finpay.settlement.dto.SettlementResponse;

public interface SettlementService {

    SettlementResponse settle(SettlementRequest request);
}
