
package com.learneo.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.WalletTransactionResponse;
import com.learneo.service.WalletTransactionService;

@RestController
@RequestMapping("/api/wallet-transactions")
public class WalletTransactionController {

    private final WalletTransactionService transactionService;

    public WalletTransactionController(
            WalletTransactionService transactionService) {

        this.transactionService = transactionService;
    }

    @GetMapping("/my")
    public List<WalletTransactionResponse> getMyTransactions(
            Authentication authentication) {

        return transactionService.getUserTransactions(
                authentication.getName());
    }

    @GetMapping("/wallet/{walletId}")
    public List<WalletTransactionResponse> getWalletTransactions(
            @PathVariable Long walletId,
            Authentication authentication) {

        return transactionService.getWalletTransactions(
                walletId, authentication.getName());
    }
}
