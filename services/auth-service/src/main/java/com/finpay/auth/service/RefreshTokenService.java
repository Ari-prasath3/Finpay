package com.finpay.auth.service;
import com.finpay.auth.entity.RefreshToken;
public interface RefreshTokenService {

    RefreshToken createRefreshToken(String customerId);
    RefreshToken verifyRefreshToken(String token);
    void revokeRefreshToken(String customerId);
}
