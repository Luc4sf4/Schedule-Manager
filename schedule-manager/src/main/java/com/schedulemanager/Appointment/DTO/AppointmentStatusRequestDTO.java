package com.schedulemanager.Appointment.DTO;

import jakarta.validation.constraints.NotNull;

import com.schedulemanager.Appointment.Entity.AppointmentStatus;

public record AppointmentStatusRequestDTO(
    @NotNull AppointmentStatus status
) {
}
