package com.baharmonfared.wallet.identity.internal.dto;

public record LoginResponse(
        String accessToken,
//        String refreshToken,
        String tokenType,
        long expireIn
) {
}
