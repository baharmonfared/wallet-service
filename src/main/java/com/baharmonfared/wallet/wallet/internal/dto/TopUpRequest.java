package com.baharmonfared.wallet.wallet.internal.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TopUpRequest(
        @Digits(integer = 17, fraction = 2)
        @DecimalMin(value = "0.00", inclusive = false,message = "Amount must be greter than zero")
        @NotNull
        BigDecimal amount

) {
}
