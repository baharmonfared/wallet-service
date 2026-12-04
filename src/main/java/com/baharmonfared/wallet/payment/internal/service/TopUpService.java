package com.baharmonfared.wallet.payment.internal.service;

import com.baharmonfared.wallet.payment.internal.model.Transaction;
import com.baharmonfared.wallet.payment.internal.repository.TransactionRepository;
import com.baharmonfared.wallet.wallet.internal.dto.TopUpResponse;
import com.baharmonfared.wallet.wallet.internal.model.Account;
import com.baharmonfared.wallet.wallet.internal.repository.AccountRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TopUpService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public TopUpResponse topUp(Long userId, BigDecimal amount, String idempotencyKey){
        Account account= accountRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new RuntimeException("wallet not fount"));

        String requestHash = generateRequestHash(amount, account.getCurrency());
        var existingTransaction = transactionRepository.findByInitiatorAccount_IdAndIdempotencyKey(account.getId(), idempotencyKey);
        if (existingTransaction.isPresent()) {
            Transaction existing = existingTransaction.get();
            if (!existing.getRequestHash().equals(requestHash)){
                throw new IllegalStateException("idempotencyKey already used with different request");
            }
            return new TopUpResponse(
                    existing.getId(),
                    existing.getAmount(),
                    existing.getCurrency(),
                    account.getBalance(),
                    existing.getType()
            );
        }
        account.setBalance(account.getBalance().add(amount));

        Transaction transaction= new Transaction();
        transaction.setType("TOPUP");
        transaction.setAmount(amount);
        transaction.setFromAccount(null);
        transaction.setIdempotencyKey(idempotencyKey);
        transaction.setRequestHash(requestHash);
        transaction.setInitiatorAccount(account);
        transaction.setCurrency(account.getCurrency());
        transaction.setToAccountId(account.getId());

        Transaction saveTransaction= transactionRepository.save(transaction);

        return new TopUpResponse(
                saveTransaction.getId(),
                amount,
                account.getCurrency(),
                account.getBalance(),
                "TopUp"
        );

    }
    private String generateRequestHash(BigDecimal amount, String currency){
        try {
            String requestData= amount.stripTrailingZeros().toPlainString() + "|" +currency;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash= digest.digest(requestData.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available",e);
        }
    }


}
