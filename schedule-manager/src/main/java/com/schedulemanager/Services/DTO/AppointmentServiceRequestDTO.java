package com.schedulemanager.Services.DTO;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AppointmentServiceRequestDTO(
    @NotNull @Positive Long companyId,
    @NotBlank String name,
    String description,
    @NotNull @DecimalMin("0.0") @Digits(integer = 8, fraction = 2) BigDecimal price,
    @NotNull @Positive @Max(1440) Integer durationMinutes,
    @NotNull Boolean active
) {
}
