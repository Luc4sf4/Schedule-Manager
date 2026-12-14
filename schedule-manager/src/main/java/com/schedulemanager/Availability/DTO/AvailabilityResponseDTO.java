package com.schedulemanager.Availability.DTO;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record AvailabilityResponseDTO(
    Long id,
    Long companyId,
    DayOfWeek dayOfWeek,
    LocalTime startTime,
    LocalTime endTime,
    Boolean active,
    LocalDateTime createdAt
) {
}
