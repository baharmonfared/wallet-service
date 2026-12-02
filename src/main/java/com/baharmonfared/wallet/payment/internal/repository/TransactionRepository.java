package com.baharmonfared.wallet.payment.internal.repository;

import com.baharmonfared.wallet.payment.internal.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
