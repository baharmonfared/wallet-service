package com.baharmonfared.wallet.wallet.internal.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "accounts", schema = "public")
public class Account {

    @Id
    @SequenceGenerator(name = "account_generator",
    sequenceName = "accounts_id_seq",
    allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance= BigDecimal.ZERO;

    @Version
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    protected void create(){
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

}