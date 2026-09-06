package com.finpay.settlement.controller;


import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.finpay.settlement.dto.SettlementRequest;
import com.finpay.settlement.dto.SettlementResponse;
import com.finpay.settlement.service.SettlementService;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/v1/settlements")
public class SettlementController {


    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping
    public ResponseEntity<SettlementResponse> settle(@RequestBody SettlementRequest request) {
        return ResponseEntity.ok(settlementService.settle(request));
    }
}
