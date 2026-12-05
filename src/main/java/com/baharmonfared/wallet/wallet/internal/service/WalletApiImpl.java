package com.baharmonfared.wallet.wallet.internal.service;

import com.baharmonfared.wallet.wallet.api.WalletApi;
import com.baharmonfared.wallet.wallet.api.WalletDto;
import com.baharmonfared.wallet.wallet.internal.model.Account;
import com.baharmonfared.wallet.wallet.internal.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletApiImpl implements WalletApi {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public WalletDto lockWalletForUser(Long userId) {
        Account account= accountRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new RuntimeException("wallet Not Found"));

        return toWalletDto(account);
    }

    @Override
    @Transactional
    public WalletDto credit(Long accountId, BigDecimal amount) {
        Account account= accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Wallet Not Found"));
        account.setBalance(account.getBalance().add(amount));
        return toWalletDto(account);
    }

    private WalletDto toWalletDto(Account account){
        return new WalletDto(
                account.getId(),
                account.getCurrency(),
                account.getBalance()
        );
    }
}
