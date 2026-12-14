package com.schedulemanager.Payment.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.schedulemanager.Payment.Entity.PaymentMethod;

public record PaymentResponseDTO(
    Long id,
    Long appointmentId,
    BigDecimal amount,
    PaymentMethod paymentMethod,
    LocalDateTime paidAt,
    String note,
    LocalDateTime createdAt
) {
}
