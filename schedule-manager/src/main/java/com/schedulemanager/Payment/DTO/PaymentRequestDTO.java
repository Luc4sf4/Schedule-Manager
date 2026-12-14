package com.schedulemanager.Payment.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.schedulemanager.Payment.Entity.PaymentMethod;

public record PaymentRequestDTO(
    // O ID precisa ser positivo e apontar para um agendamento existente.
    @NotNull @Positive Long appointmentId,
    @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal amount,
    @NotNull PaymentMethod paymentMethod,
    // Se não for informado na criação, a entidade usa o horário atual.
    @PastOrPresent LocalDateTime paidAt,
    @Size(max = 2000) String note
) {
}
