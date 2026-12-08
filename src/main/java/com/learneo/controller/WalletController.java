
package com.learneo.controller;

import java.math.BigDecimal;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.WalletResponse;
import com.learneo.service.WalletService;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public WalletResponse createWallet(Authentication authentication) {
        return walletService.createWallet(authentication.getName());
    }

    @GetMapping
    public WalletResponse getWallet(Authentication authentication) {
        return walletService.getWallet(authentication.getName());
    }

    @PutMapping("/withdraw")
    public WalletResponse withdrawBalance(
            @RequestParam BigDecimal amount,
            Authentication authentication) {

        return walletService.withdrawBalance(
                authentication.getName(), amount);
    }
}
