package com.schedulemanager.Availability.DTO;

import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AvailabilityRequestDTO(
    // @NotNull exige todos os campos; @Valid na controller ativa essas verificações.
    @NotNull @Positive Long companyId,
    @NotNull DayOfWeek dayOfWeek,
    @NotNull LocalTime startTime,
    @NotNull LocalTime endTime,
    @NotNull Boolean active
) {

    // Evita horários vazios, invertidos ou com início e fim iguais.
    @AssertTrue(message = "O horário final deve ser posterior ao horário inicial")
    public boolean isTimeRangeValid() {
        return startTime == null || endTime == null || endTime.isAfter(startTime);
    }
}
