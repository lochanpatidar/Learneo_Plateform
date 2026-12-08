package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.WalletTransaction;

public interface WalletTransactionRepository
        extends JpaRepository<WalletTransaction, Long> {

    List<WalletTransaction> findByWalletUserIdOrderByCreatedAtDesc(Long userId);

    List<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(Long walletId);
}