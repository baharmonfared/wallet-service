package com.baharmonfared.wallet.wallet.internal.controller;


import com.baharmonfared.wallet.identity.internal.dto.WalletResponse;
import com.baharmonfared.wallet.shared.security.AuthenticatedUser;
import com.baharmonfared.wallet.wallet.internal.dto.BalanceResponse;
import com.baharmonfared.wallet.wallet.internal.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet")
public class WalletController {

    private final WalletService walletService;

    @Operation(summary = "Get current user's Wallet")
    @GetMapping
    public ResponseEntity<WalletResponse> getWallet(@AuthenticationPrincipal AuthenticatedUser authenticatedUser){
        return ResponseEntity.ok(walletService.getWallet(authenticatedUser));
    }

    @Operation(summary = "Get current wallet balance")
    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(@AuthenticationPrincipal AuthenticatedUser authenticatedUser){
        return ResponseEntity.ok(walletService.getBalance(authenticatedUser));
    }
}
