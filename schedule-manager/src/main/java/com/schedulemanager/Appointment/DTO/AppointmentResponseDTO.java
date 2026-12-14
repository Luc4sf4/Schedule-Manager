package com.schedulemanager.Appointment.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.schedulemanager.Appointment.Entity.AppointmentStatus;

public record AppointmentResponseDTO(
    Long id,
    Long companyId,
    Long clientId,
    Long offeredServiceId,
    LocalDateTime startAt,
    LocalDateTime endAt,
    BigDecimal agreedPrice,
    AppointmentStatus status,
    String note,
    LocalDateTime createdAt
) {
}
