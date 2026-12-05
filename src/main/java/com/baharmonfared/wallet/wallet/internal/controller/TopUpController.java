package com.baharmonfared.wallet.wallet.internal.controller;


import com.baharmonfared.wallet.payment.internal.service.TopUpService;
import com.baharmonfared.wallet.shared.security.AuthenticatedUser;
import com.baharmonfared.wallet.wallet.internal.dto.TopUpRequest;
import com.baharmonfared.wallet.wallet.internal.dto.TopUpResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet", description = "Wallet management Api")
public class TopUpController {

    private final TopUpService topUpService;

    @Operation(summary = "TopUp wallet")
    @PostMapping("/top-up")
    public ResponseEntity<TopUpResponse>  topUp(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TopUpRequest request){
        TopUpResponse response= topUpService.topUp(authenticatedUser.getUserId(),request.amount(), idempotencyKey);
        return ResponseEntity.ok(response);
    }
}
