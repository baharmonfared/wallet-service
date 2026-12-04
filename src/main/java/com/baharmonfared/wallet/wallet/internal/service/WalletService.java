package com.baharmonfared.wallet.wallet.internal.service;


import com.baharmonfared.wallet.identity.internal.dto.WalletResponse;
import com.baharmonfared.wallet.shared.exception.WalletNotFoundException;
import com.baharmonfared.wallet.shared.security.AuthenticatedUser;
import com.baharmonfared.wallet.wallet.internal.dto.BalanceResponse;
import com.baharmonfared.wallet.wallet.internal.model.Account;
import com.baharmonfared.wallet.wallet.internal.repository.AccountRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final AccountRepository repository;

    @Transactional(readOnly = true)
    public WalletResponse getWallet(AuthenticatedUser authenticatedUser){
        Account account= repository.findByUserId(authenticatedUser.getUserId())
                .orElseThrow(() -> new WalletNotFoundException("wallet not found"));

        return new WalletResponse(
                account.getId(),
                authenticatedUser.getUserId(),
                account.getBalance(),
                account.getCurrency()
        );
    }
    @Transactional(readOnly = true)
    public BalanceResponse getBalance(AuthenticatedUser authenticatedUser){
        Account account= repository.findByUserId(authenticatedUser.getUserId())
                .orElseThrow(() -> new WalletNotFoundException("wallet not found"));
        return new BalanceResponse(account.getBalance());
    }
}
