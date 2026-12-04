package com.baharmonfared.wallet.payment.internal.model;

import com.baharmonfared.wallet.wallet.internal.model.Account;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "transactions", schema = "public")
public class Transaction {
    @Id
    @SequenceGenerator(name = "transactions_generator",
    sequenceName = "transactions_id_seq",
    allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 20)
    @NotNull
    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    @NotNull
    @Column(name = "to_account_id", nullable = false)
    private Long toAccountId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "initiator_account_id", nullable = false)
    private Account initiatorAccount;

    @NotNull
    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Size(max = 3)
    @NotNull
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Size(max = 64)
    @NotNull
    @Column(name = "idempotency_key", nullable = false, length = 64)
    private String idempotencyKey;

    @Size(max = 64)
    @NotNull
    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate(){
        createdAt = Instant.now();
    }


}