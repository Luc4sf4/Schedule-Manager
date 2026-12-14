package com.schedulemanager.Appointment.DTO;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AppointmentRequestDTO(
    // IDs positivos e obrigatórios permitem validar cada relação antes de salvar.
    @NotNull @Positive Long companyId,
    @NotNull @Positive Long clientId,
    @NotNull @Positive Long offeredServiceId,
    @NotNull LocalDateTime startAt,
    @Size(max = 2000) String note
) {
}
