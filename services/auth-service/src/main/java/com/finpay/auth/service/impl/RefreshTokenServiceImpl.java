package com.finpay.auth.service.impl;

import com.finpay.auth.entity.RefreshToken;
import com.finpay.auth.exception.RefreshTokenExpiredException;
import com.finpay.auth.exception.RefreshTokenRevokedException;
import com.finpay.auth.exception.UserNotFoundException;
import com.finpay.auth.repository.RefreshTokenRepository;
import com.finpay.auth.security.JwtService;
import com.finpay.auth.service.RefreshTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    public RefreshTokenServiceImpl(
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }
    @Override
    @Transactional
    public RefreshToken createRefreshToken(String customerId) {

        // Remove previous refresh token
        refreshTokenRepository.deleteByCustomerId(customerId);

        // Generate new refresh JWT
        String token = jwtService.generateRefreshToken(customerId);

        RefreshToken refreshToken = RefreshToken.builder()
                .customerId(customerId)
                .token(token)
                .expiryDate(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .createdAt(LocalDateTime.now())
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyRefreshToken(String token) {

        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(token)
                .orElseThrow(() ->
                        new UserNotFoundException("Refresh token not found"));

        if (refreshToken.getRevoked()) {
            throw new RefreshTokenRevokedException(
                    "Refresh token has been revoked.");
        }

        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RefreshTokenExpiredException(
                    "Refresh token has expired.");
        }

        if (!jwtService.isRefreshTokenValid(token)) {
            throw new RefreshTokenExpiredException(
                    "Invalid refresh token.");
        }

        return refreshToken;
    }

    @Override
    public void revokeRefreshToken(String customerId) {

        RefreshToken refreshToken = refreshTokenRepository
                .findByCustomerId(customerId)
                .orElseThrow(() ->
                        new UserNotFoundException("Refresh token not found"));

        refreshToken.setRevoked(true);

        refreshTokenRepository.save(refreshToken);
    }
}