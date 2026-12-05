package com.baharmonfared.wallet.wallet.api;

import java.math.BigDecimal;

public record WalletDto(
        Long accountId,
        String currency,
        BigDecimal balance
) {
}
