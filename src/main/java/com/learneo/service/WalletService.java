
package com.learneo.service;

import java.math.BigDecimal;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.WalletResponse;
import com.learneo.entity.User;
import com.learneo.entity.Wallet;
import com.learneo.entity.WalletTransaction;
import com.learneo.repository.UserRepository;
import com.learneo.repository.WalletRepository;
import com.learneo.repository.WalletTransactionRepository;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final WalletTransactionRepository transactionRepository;

    public WalletService(
            WalletRepository walletRepository,
            UserRepository userRepository,
            WalletTransactionRepository transactionRepository) {

        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public WalletResponse createWallet(String email) {

        User user = getAuthenticatedUser(email);

        if (walletRepository.existsByUserId(user.getId())) {
            throw new IllegalStateException("Wallet already exists");
        }

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(BigDecimal.ZERO);

        return convertToResponse(walletRepository.save(wallet));
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(String email) {

        User user = getAuthenticatedUser(email);

        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        return convertToResponse(wallet);
    }

    @Transactional
    public WalletResponse withdrawBalance(String email, BigDecimal amount) {

        validateAmount(amount);

        User user = getAuthenticatedUser(email);

        Wallet wallet = walletRepository.findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient wallet balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));

        walletRepository.save(wallet);

        saveTransaction(
                wallet,
                amount,
                "WITHDRAW",
                "Amount withdrawn from wallet"
        );

        return convertToResponse(wallet);
    }

    private void saveTransaction(
            Wallet wallet,
            BigDecimal amount,
            String type,
            String description) {

        WalletTransaction transaction = new WalletTransaction();

        transaction.setWallet(wallet);
        transaction.setAmount(amount);
        transaction.setTransactionType(type);
        transaction.setDescription(description);

        transactionRepository.save(transaction);
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than 2 decimal places");
        }
    }

    private WalletResponse convertToResponse(Wallet wallet) {

        WalletResponse response = new WalletResponse();

        response.setId(wallet.getId());
        response.setUserId(wallet.getUser().getId());
        response.setUserName(wallet.getUser().getName());
        response.setBalance(wallet.getBalance());
        response.setUpdatedAt(wallet.getUpdatedAt());

        return response;
    }
}
