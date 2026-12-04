package com.baharmonfared.wallet.wallet.internal.dto;

import java.math.BigDecimal;

public record BalanceResponse(
        BigDecimal balance
) {
}
