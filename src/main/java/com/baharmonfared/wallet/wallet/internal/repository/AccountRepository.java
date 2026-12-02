package com.baharmonfared.wallet.wallet.internal.repository;

import com.baharmonfared.wallet.wallet.internal.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
     Optional<Account> findByUserId(Long userId);
}
