package com.baharmonfared.wallet.wallet.internal.controller;


import com.baharmonfared.wallet.payment.internal.service.TopUpService;
import com.baharmonfared.wallet.shared.security.AuthenticatedUser;
import com.baharmonfared.wallet.wallet.internal.dto.TopUpRequest;
import com.baharmonfared.wallet.wallet.internal.dto.TopUpResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
public class TopUpController {

    private final TopUpService topUpService;

    @PostMapping("/top-up")
    public ResponseEntity<TopUpResponse>  topUp(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TopUpRequest request){
        TopUpResponse response= topUpService.topUp(authenticatedUser.getUserId(),request.amount(), idempotencyKey);
        return ResponseEntity.ok(response);
    }
}
