package com.baharmonfared.wallet.payment.internal.repository;

import com.baharmonfared.wallet.payment.internal.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByInitiatorAccount_IdAndIdempotencyKey(Long accessId, String idempotencyKey);
}
