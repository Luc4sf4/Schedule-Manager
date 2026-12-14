package com.schedulemanager.Availability.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.schedulemanager.Appointment.Entity.Appointment;
import com.schedulemanager.Appointment.Entity.AppointmentStatus;
import com.schedulemanager.Appointment.Repository.AppointmentRepository;
import com.schedulemanager.Availability.DTO.AvailableSlotResponseDTO;
import com.schedulemanager.Availability.Entity.Availability;
import com.schedulemanager.Availability.Repository.AvailabilityRepository;
import com.schedulemanager.Company.Entity.Company;
import com.schedulemanager.Company.Repository.ComapanyRepository;
import com.schedulemanager.Services.Entity.AppointmentService;
import com.schedulemanager.Services.Repository.AppointmentServiceRepository;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    private AvailabilityRepository availabilityRepository;

    @Mock
    private ComapanyRepository companyRepository;

    @Mock
    private AppointmentServiceRepository serviceRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AvailabilityService availabilityService;

    @Test
    void returnsOnlySlotsThatFitTheServiceAndAvoidExistingAppointments() {
        Long companyId = 1L;
        Long serviceId = 2L;
        LocalDate date = LocalDate.now().plusDays(2);
        Company company = new Company();
        company.setId(companyId);
        company.setActive(true);

        AppointmentService offeredService = new AppointmentService();
        offeredService.setId(serviceId);
        offeredService.setCompany(company);
        offeredService.setDurationMinutes(60);
        offeredService.setActive(true);

        Availability availability = new Availability();
        availability.setCompany(company);
        availability.setDayOfWeek(date.getDayOfWeek());
        availability.setStartTime(LocalTime.of(9, 0));
        availability.setEndTime(LocalTime.of(12, 0));
        availability.setActive(true);

        Appointment existingAppointment = new Appointment();
        existingAppointment.setStartAt(date.atTime(10, 0));
        existingAppointment.setEndAt(date.atTime(11, 0));
        existingAppointment.setStatus(AppointmentStatus.CONFIRMED);

        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        when(serviceRepository.findByIdAndCompany_IdAndActiveTrue(serviceId, companyId))
            .thenReturn(Optional.of(offeredService));
        when(availabilityRepository.findAllByCompany_IdAndDayOfWeekAndActiveTrue(
            companyId,
            date.getDayOfWeek()
        )).thenReturn(List.of(availability));
        when(appointmentRepository.findOverlapping(
            companyId,
            date.atStartOfDay(),
            date.plusDays(1).atStartOfDay(),
            AppointmentStatus.CANCELLED
        )).thenReturn(List.of(existingAppointment));

        List<AvailableSlotResponseDTO> slots =
            availabilityService.findAvailableSlots(companyId, serviceId, date);

        assertEquals(List.of(
            new AvailableSlotResponseDTO(date.atTime(9, 0), date.atTime(10, 0)),
            new AvailableSlotResponseDTO(date.atTime(11, 0), date.atTime(12, 0))
        ), slots);
    }
}
