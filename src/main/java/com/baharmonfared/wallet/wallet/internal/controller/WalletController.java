package com.baharmonfared.wallet.wallet.internal.controller;


import com.baharmonfared.wallet.identity.internal.dto.WalletResponse;
import com.baharmonfared.wallet.shared.security.AuthenticatedUser;
import com.baharmonfared.wallet.wallet.internal.dto.BalanceResponse;
import com.baharmonfared.wallet.wallet.internal.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    public ResponseEntity<WalletResponse> getWallet(@AuthenticationPrincipal AuthenticatedUser authenticatedUser){
        return ResponseEntity.ok(walletService.getWallet(authenticatedUser));
    }

    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(@AuthenticationPrincipal AuthenticatedUser authenticatedUser){
        return ResponseEntity.ok(walletService.getBalance(authenticatedUser));
    }

}
