package com.baharmonfared.wallet.wallet.internal.dto;

import java.math.BigDecimal;

public record TopUpResponse(
        Long transactionId,
        BigDecimal amount,
        String currency,
        BigDecimal balance,
        String type
) {
}
