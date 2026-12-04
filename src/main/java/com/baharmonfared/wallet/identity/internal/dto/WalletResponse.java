package com.baharmonfared.wallet.identity.internal.dto;

import java.math.BigDecimal;

public record WalletResponse(
        long accountId,
        long userId,
        BigDecimal balance,
        String currency
) {
}
