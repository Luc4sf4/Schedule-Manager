package com.schedulemanager.Payment.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.schedulemanager.Appointment.Entity.Appointment;
import com.schedulemanager.Appointment.Repository.AppointmentRepository;
import com.schedulemanager.Payment.DTO.PaymentRequestDTO;
import com.schedulemanager.Payment.Entity.Payment;
import com.schedulemanager.Payment.Entity.PaymentMethod;
import com.schedulemanager.Payment.Repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    private PaymentService paymentService;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(paymentRepository, appointmentRepository);
        appointment = new Appointment();
        appointment.setId(5L);
        appointment.setAgreedPrice(new BigDecimal("80.00"));
    }

    @Test
    void reportsReceivedAndRemainingAmounts() {
        when(appointmentRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(appointment));
        when(paymentRepository.sumAmountsForAppointment(5L)).thenReturn(new BigDecimal("30.00"));

        var balance = paymentService.getBalance(5L);

        assertEquals(new BigDecimal("30.00"), balance.amountReceived());
        assertEquals(new BigDecimal("50.00"), balance.remainingAmount());
        assertEquals(false, balance.paidInFull());
    }

    @Test
    void rejectsPaymentThatExceedsRemainingAmount() {
        when(appointmentRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(appointment));
        when(paymentRepository.sumAmountsForAppointment(5L)).thenReturn(new BigDecimal("70.00"));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> paymentService.create(new PaymentRequestDTO(
                5L,
                new BigDecimal("11.00"),
                PaymentMethod.PIX,
                null,
                null
            ))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(paymentRepository, never()).save(any(Payment.class));
    }
}
