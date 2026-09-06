package com.finpay.auth.repository;

import com.finpay.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.customerId = :customerId")
    void deleteByCustomerId(String customerId);

    Optional<RefreshToken> findByCustomerId(String customerId);

    Optional<RefreshToken> findByToken(String token);
}