package com.baharmonfared.wallet.wallet.api;

import java.math.BigDecimal;

public interface WalletApi {

    WalletDto lockWalletForUser(Long userId);

    WalletDto credit(Long accountId, BigDecimal amount);
}
