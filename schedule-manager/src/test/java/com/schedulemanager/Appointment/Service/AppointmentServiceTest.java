package com.schedulemanager.Appointment.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.schedulemanager.Appointment.DTO.AppointmentRequestDTO;
import com.schedulemanager.Appointment.DTO.AppointmentResponseDTO;
import com.schedulemanager.Appointment.Entity.Appointment;
import com.schedulemanager.Appointment.Entity.AppointmentStatus;
import com.schedulemanager.Appointment.Repository.AppointmentRepository;
import com.schedulemanager.Availability.Entity.Availability;
import com.schedulemanager.Availability.Repository.AvailabilityRepository;
import com.schedulemanager.Client.Entity.Client;
import com.schedulemanager.Client.Repository.ClientRepositroy;
import com.schedulemanager.Company.Entity.Company;
import com.schedulemanager.Company.Repository.ComapanyRepository;
import com.schedulemanager.Payment.Repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private AvailabilityRepository availabilityRepository;

    @Mock
    private ComapanyRepository companyRepository;

    @Mock
    private ClientRepositroy clientRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private com.schedulemanager.Services.Repository.AppointmentServiceRepository
        offeredServiceRepository;

    private AppointmentService appointmentService;
    private Company company;
    private Client client;
    private com.schedulemanager.Services.Entity.AppointmentService offeredService;
    private Availability availability;
    private LocalDateTime startAt;

    @BeforeEach
    void setUp() {
        appointmentService = new AppointmentService(
            appointmentRepository,
            availabilityRepository,
            companyRepository,
            clientRepository,
            paymentRepository,
            offeredServiceRepository
        );

        startAt = LocalDate.now().plusDays(2).atTime(10, 0);

        company = new Company();
        company.setId(1L);
        company.setActive(true);

        client = new Client();
        client.setId(2L);
        client.setActive(true);

        offeredService = new com.schedulemanager.Services.Entity.AppointmentService();
        offeredService.setId(3L);
        offeredService.setCompany(company);
        offeredService.setDurationMinutes(60);
        offeredService.setPrice(new BigDecimal("80.00"));
        offeredService.setActive(true);

        availability = new Availability();
        availability.setCompany(company);
        availability.setDayOfWeek(startAt.getDayOfWeek());
        availability.setStartTime(startAt.toLocalTime().minusHours(1));
        availability.setEndTime(startAt.toLocalTime().plusHours(2));
        availability.setActive(true);

        when(companyRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(company));
        when(clientRepository.findById(2L)).thenReturn(Optional.of(client));
        when(offeredServiceRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(offeredService));
        when(availabilityRepository.findAllByCompany_IdAndDayOfWeekAndActiveTrue(
            1L,
            startAt.getDayOfWeek()
        )).thenReturn(List.of(availability));
    }

    @Test
    void createsAppointmentUsingServiceDurationAndPrice() {
        when(appointmentRepository.findOverlapping(
            1L,
            startAt,
            startAt.plusMinutes(60),
            AppointmentStatus.CANCELLED
        )).thenReturn(List.of());
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> {
            Appointment saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        AppointmentResponseDTO result = appointmentService.create(
            new AppointmentRequestDTO(1L, 2L, 3L, startAt, "Primeira consulta")
        );

        assertEquals(startAt.plusMinutes(60), result.endAt());
        assertEquals(new BigDecimal("80.00"), result.agreedPrice());
        assertEquals(AppointmentStatus.PENDING, result.status());
    }

    @Test
    void rejectsAppointmentWhenTheTimeIsAlreadyOccupied() {
        Appointment existingAppointment = new Appointment();
        existingAppointment.setId(99L);
        existingAppointment.setStartAt(startAt);
        existingAppointment.setEndAt(startAt.plusMinutes(60));
        existingAppointment.setStatus(AppointmentStatus.CONFIRMED);
        when(appointmentRepository.findOverlapping(
            1L,
            startAt,
            startAt.plusMinutes(60),
            AppointmentStatus.CANCELLED
        )).thenReturn(List.of(existingAppointment));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> appointmentService.create(
                new AppointmentRequestDTO(1L, 2L, 3L, startAt, null)
            )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }
}
