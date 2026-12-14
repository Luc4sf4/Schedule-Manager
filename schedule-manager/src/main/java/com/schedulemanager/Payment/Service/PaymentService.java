package com.schedulemanager.Payment.Service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.schedulemanager.Appointment.Entity.Appointment;
import com.schedulemanager.Appointment.Repository.AppointmentRepository;
import com.schedulemanager.Payment.DTO.PaymentBalanceResponseDTO;
import com.schedulemanager.Payment.DTO.PaymentRequestDTO;
import com.schedulemanager.Payment.DTO.PaymentResponseDTO;
import com.schedulemanager.Payment.Entity.Payment;
import com.schedulemanager.Payment.Repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final AppointmentRepository appointmentRepository;

    public PaymentService(
        PaymentRepository repository,
        AppointmentRepository appointmentRepository
    ) {
        this.repository = repository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public PaymentResponseDTO create(PaymentRequestDTO request) {
        Appointment appointment = getAppointmentForUpdate(request.appointmentId());
        ensureAmountFitsBalance(
            appointment,
            request.amount(),
            getAmountReceived(request.appointmentId())
        );

        Payment payment = new Payment();
        copyRequestFields(request, payment, appointment);
        return convertToDTO(repository.save(payment));
    }

    public PaymentResponseDTO findById(Long id) {
        return convertToDTO(getEntityById(id));
    }

    public List<PaymentResponseDTO> findAll() {
        return repository.findAll()
            .stream()
            .map(this::convertToDTO)
            .toList();
    }

    @Transactional
    public PaymentResponseDTO update(Long id, PaymentRequestDTO request) {
        Payment payment = getEntityForUpdate(id);
        Long oldAppointmentId = payment.getAppointment().getId();
        Long newAppointmentId = request.appointmentId();

        Appointment targetAppointment;
        BigDecimal amountAlreadyReceivedFromOtherPayments;

        if (oldAppointmentId.equals(newAppointmentId)) {
            targetAppointment = getAppointmentForUpdate(newAppointmentId);
            amountAlreadyReceivedFromOtherPayments =
                getAmountReceived(newAppointmentId).subtract(payment.getAmount());
        } else {
            // Locks in ID order to avoid deadlocks when two payments are moved concurrently.
            if (oldAppointmentId < newAppointmentId) {
                getAppointmentForUpdate(oldAppointmentId);
                targetAppointment = getAppointmentForUpdate(newAppointmentId);
            } else {
                targetAppointment = getAppointmentForUpdate(newAppointmentId);
                getAppointmentForUpdate(oldAppointmentId);
            }
            amountAlreadyReceivedFromOtherPayments = getAmountReceived(newAppointmentId);
        }

        ensureAmountFitsBalance(
            targetAppointment,
            request.amount(),
            amountAlreadyReceivedFromOtherPayments
        );

        copyRequestFields(request, payment, targetAppointment);
        return convertToDTO(repository.save(payment));
    }

    @Transactional
    public void delete(Long id) {
        Payment payment = getEntityForUpdate(id);
        getAppointmentForUpdate(payment.getAppointment().getId());
        repository.delete(payment);
    }

    @Transactional
    public PaymentBalanceResponseDTO getBalance(Long appointmentId) {
        Appointment appointment = getAppointmentForUpdate(appointmentId);
        BigDecimal amountReceived = getAmountReceived(appointmentId);
        BigDecimal remainingAmount = appointment.getAgreedPrice().subtract(amountReceived);

        return new PaymentBalanceResponseDTO(
            appointmentId,
            appointment.getAgreedPrice(),
            amountReceived,
            remainingAmount,
            remainingAmount.signum() <= 0
        );
    }

    private Payment getEntityById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Pagamento não encontrado"
            ));
    }

    private Payment getEntityForUpdate(Long id) {
        return repository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Pagamento não encontrado"
            ));
    }

    // O lock no agendamento coordena pagamentos concorrentes para que o saldo não seja excedido.
    private Appointment getAppointmentForUpdate(Long id) {
        return appointmentRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Agendamento não encontrado"
            ));
    }

    private BigDecimal getAmountReceived(Long appointmentId) {
        BigDecimal amountReceived = repository.sumAmountsForAppointment(appointmentId);
        return amountReceived == null ? BigDecimal.ZERO : amountReceived;
    }

    private void ensureAmountFitsBalance(
        Appointment appointment,
        BigDecimal newAmount,
        BigDecimal amountAlreadyReceived
    ) {
        BigDecimal remainingAmount = appointment.getAgreedPrice().subtract(amountAlreadyReceived);
        if (newAmount.compareTo(remainingAmount) > 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O pagamento excede o saldo restante do agendamento"
            );
        }
    }

    private void copyRequestFields(
        PaymentRequestDTO request,
        Payment payment,
        Appointment appointment
    ) {
        payment.setAppointment(appointment);
        payment.setAmount(request.amount());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setNote(request.note());

        // Em atualização, omitir paidAt preserva a data existente.
        if (request.paidAt() != null) {
            payment.setPaidAt(request.paidAt());
        }
    }

    private PaymentResponseDTO convertToDTO(Payment payment) {
        return new PaymentResponseDTO(
            payment.getId(),
            payment.getAppointment().getId(),
            payment.getAmount(),
            payment.getPaymentMethod(),
            payment.getPaidAt(),
            payment.getNote(),
            payment.getCreatedAt()
        );
    }
}
