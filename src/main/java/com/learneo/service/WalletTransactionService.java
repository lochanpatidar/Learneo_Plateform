
package com.learneo.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.WalletTransactionResponse;
import com.learneo.entity.User;
import com.learneo.entity.Wallet;
import com.learneo.entity.WalletTransaction;
import com.learneo.repository.UserRepository;
import com.learneo.repository.WalletRepository;
import com.learneo.repository.WalletTransactionRepository;

@Service
public class WalletTransactionService {

    private final WalletTransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    public WalletTransactionService(
            WalletTransactionRepository transactionRepository,
            WalletRepository walletRepository,
            UserRepository userRepository) {

        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional(readOnly = true)
    public List<WalletTransactionResponse> getUserTransactions(String email) {

        User user = getAuthenticatedUser(email);

        List<WalletTransaction> transactions =
                transactionRepository
                .findByWalletUserIdOrderByCreatedAtDesc(user.getId());

        return transactions.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WalletTransactionResponse> getWalletTransactions(
            Long walletId, String email) {

        User user = getAuthenticatedUser(email);

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (!wallet.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You cannot access another user's wallet transactions");
        }

        List<WalletTransaction> transactions =
                transactionRepository
                .findByWalletIdOrderByCreatedAtDesc(walletId);

        return transactions.stream()
                .map(this::convertToResponse)
                .toList();
    }

    private WalletTransactionResponse convertToResponse(
            WalletTransaction transaction) {

        WalletTransactionResponse response =
                new WalletTransactionResponse();

        response.setId(transaction.getId());
        response.setWalletId(transaction.getWallet().getId());
        response.setUserId(transaction.getWallet().getUser().getId());
        response.setAmount(transaction.getAmount());
        response.setTransactionType(transaction.getTransactionType());
        response.setDescription(transaction.getDescription());
        response.setCreatedAt(transaction.getCreatedAt());

        return response;
    }
}
