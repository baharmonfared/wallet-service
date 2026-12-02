package com.baharmonfared.wallet.wallet.internal.listener;


import com.baharmonfared.wallet.identity.api.event.UserRegistered;
import com.baharmonfared.wallet.wallet.internal.model.Account;
import com.baharmonfared.wallet.wallet.internal.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Component
@RequiredArgsConstructor
public class WalletEventListener {

    private final AccountRepository accountRepository;

    @Value("${wallet.default-currency}")
    private String defaultCurrency;

    @EventListener
    public void handleUserRegistered(UserRegistered event){

        Account account= new Account();
        account.setUserId(event.userId());
        account.setCurrency(defaultCurrency);

        accountRepository.save(account);
    }
}
