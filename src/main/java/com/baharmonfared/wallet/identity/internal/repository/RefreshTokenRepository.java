package com.baharmonfared.wallet.identity.internal.repository;

import com.baharmonfared.wallet.identity.internal.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
}
