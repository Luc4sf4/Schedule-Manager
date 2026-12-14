package com.schedulemanager.Payment.DTO;

import java.math.BigDecimal;

public record PaymentBalanceResponseDTO(
    Long appointmentId,
    BigDecimal agreedPrice,
    BigDecimal amountReceived,
    BigDecimal remainingAmount,
    boolean paidInFull
) {
}
