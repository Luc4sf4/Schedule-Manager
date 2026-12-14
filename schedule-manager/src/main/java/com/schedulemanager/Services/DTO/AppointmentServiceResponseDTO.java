package com.schedulemanager.Services.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AppointmentServiceResponseDTO(
    Long id,
    Long companyId,
    String name,
    String description,
    BigDecimal price,
    Integer durationMinutes,
    Boolean active,
    LocalDateTime createdAt
) {
}
