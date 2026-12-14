package com.schedulemanager.Availability.DTO;

import java.time.LocalDateTime;

public record AvailableSlotResponseDTO(
    LocalDateTime startAt,
    LocalDateTime endAt
) {
}
