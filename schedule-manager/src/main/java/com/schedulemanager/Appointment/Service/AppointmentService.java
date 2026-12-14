package com.schedulemanager.Appointment.Service;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import com.schedulemanager.Services.Repository.AppointmentServiceRepository;

@Service
public class AppointmentService {

    private final AppointmentRepository repository;
    private final AvailabilityRepository availabilityRepository;
    private final ComapanyRepository companyRepository;
    private final ClientRepositroy clientRepository;
    private final PaymentRepository paymentRepository;
    private final AppointmentServiceRepository offeredServiceRepository;

    public AppointmentService(
        AppointmentRepository repository,
        AvailabilityRepository availabilityRepository,
        ComapanyRepository companyRepository,
        ClientRepositroy clientRepository,
        PaymentRepository paymentRepository,
        AppointmentServiceRepository offeredServiceRepository
    ) {
        this.repository = repository;
        this.availabilityRepository = availabilityRepository;
        this.companyRepository = companyRepository;
        this.clientRepository = clientRepository;
        this.paymentRepository = paymentRepository;
        this.offeredServiceRepository = offeredServiceRepository;
    }

    @Transactional
    public AppointmentResponseDTO create(AppointmentRequestDTO request) {
        Appointment appointment = new Appointment();
        applyBookingDetails(request, appointment, null, true);
        return convertToDTO(repository.save(appointment));
    }

    public AppointmentResponseDTO findById(Long id) {
        return convertToDTO(getEntityById(id));
    }

    public List<AppointmentResponseDTO> findAll() {
        return repository.findAll()
            .stream()
            .map(this::convertToDTO)
            .toList();
    }

    @Transactional
    public AppointmentResponseDTO update(Long id, AppointmentRequestDTO request) {
        Appointment appointment = getEntityForUpdate(id);
        applyBookingDetails(request, appointment, id, false);
        return convertToDTO(repository.save(appointment));
    }

    @Transactional
    public AppointmentResponseDTO updateStatus(Long id, AppointmentStatus status) {
        Appointment appointment = getEntityForUpdate(id);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED
            && status != AppointmentStatus.CANCELLED) {
            if (!appointment.getStartAt().isAfter(LocalDateTime.now())) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Um agendamento passado não pode ser reativado"
                );
            }
            Company company = getActiveCompanyForUpdate(appointment.getCompany().getId());
            getActiveOfferedService(appointment.getOfferedService().getId(), company);
            ensureInsideAvailability(
                company.getId(),
                appointment.getStartAt(),
                appointment.getEndAt()
            );
            ensureNoAppointmentConflict(
                company.getId(),
                appointment.getStartAt(),
                appointment.getEndAt(),
                id
            );
        }
        appointment.setStatus(status);
        return convertToDTO(repository.save(appointment));
    }

    @Transactional
    public void delete(Long id) {
        Appointment appointment = getEntityForUpdate(id);
        if (paymentRepository.existsByAppointment_Id(id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Agendamento com pagamentos não pode ser excluído; altere o status para CANCELLED"
            );
        }
        repository.delete(appointment);
    }

    private Appointment getEntityById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Agendamento não encontrado"
            ));
    }

    private Appointment getEntityForUpdate(Long id) {
        return repository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Agendamento não encontrado"
            ));
    }

    // O lock por empresa serializa reservas simultâneas para o mesmo profissional.
    private Company getActiveCompanyForUpdate(Long id) {
        Company company = companyRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Empresa não encontrada"
            ));

        if (!Boolean.TRUE.equals(company.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empresa inativa");
        }

        return company;
    }

    private Client getActiveClient(Long id) {
        Client client = clientRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Cliente não encontrado"
            ));

        if (Boolean.FALSE.equals(client.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente inativo");
        }

        return client;
    }

    private com.schedulemanager.Services.Entity.AppointmentService getActiveOfferedService(
        Long serviceId,
        Company company
    ) {
        com.schedulemanager.Services.Entity.AppointmentService offeredService =
            offeredServiceRepository.findByIdForUpdate(serviceId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Serviço não encontrado"
                ));

        if (!Boolean.TRUE.equals(offeredService.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Serviço inativo");
        }
        if (offeredService.getCompany() == null
            || !offeredService.getCompany().getId().equals(company.getId())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "O serviço não pertence à empresa selecionada"
            );
        }

        return offeredService;
    }

    // Deriva o fim e o preço do serviço cadastrado, e valida a reserva na mesma transação.
    private void applyBookingDetails(
        AppointmentRequestDTO request,
        Appointment appointment,
        Long appointmentIdToIgnore,
        boolean creating
    ) {
        Company company = getActiveCompanyForUpdate(request.companyId());
        Client client = getActiveClient(request.clientId());
        var offeredService = getActiveOfferedService(request.offeredServiceId(), company);

        if (creating && !request.startAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "O agendamento precisa começar no futuro"
            );
        }

        if (offeredService.getDurationMinutes() == null
            || offeredService.getDurationMinutes() <= 0
            || offeredService.getDurationMinutes() > 1440) {
            throw new IllegalStateException("A duração do serviço precisa ser positiva");
        }

        LocalDateTime endAt;
        try {
            endAt = request.startAt().plusMinutes(offeredService.getDurationMinutes());
        } catch (DateTimeException exception) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "A duração do serviço excede o intervalo de data permitido"
            );
        }

        ensureInsideAvailability(company.getId(), request.startAt(), endAt);
        ensureNoAppointmentConflict(
            company.getId(),
            request.startAt(),
            endAt,
            appointmentIdToIgnore
        );
        ensurePriceCoversExistingPayments(
            appointmentIdToIgnore,
            offeredService.getPrice()
        );

        appointment.setCompany(company);
        appointment.setClient(client);
        appointment.setOfferedService(offeredService);
        appointment.setStartAt(request.startAt());
        appointment.setEndAt(endAt);
        appointment.setAgreedPrice(offeredService.getPrice());
        appointment.setNote(request.note());
    }

    // Impede reduzir o preço acordado abaixo do que já foi recebido em pagamentos.
    private void ensurePriceCoversExistingPayments(Long appointmentId, BigDecimal price) {
        if (appointmentId == null) {
            return;
        }

        BigDecimal amountReceived = paymentRepository.sumAmountsForAppointment(appointmentId);
        if (amountReceived != null && amountReceived.compareTo(price) > 0) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O novo preço não pode ser menor que os pagamentos já recebidos"
            );
        }
    }

    private void ensureInsideAvailability(
        Long companyId,
        LocalDateTime startAt,
        LocalDateTime endAt
    ) {
        List<Availability> availabilities =
            availabilityRepository.findAllByCompany_IdAndDayOfWeekAndActiveTrue(
                companyId,
                startAt.getDayOfWeek()
            );
        long slotDurationNanos = Duration.between(startAt, endAt).toNanos();
        if (slotDurationNanos <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "O horário final deve ser posterior ao inicial"
            );
        }
        boolean fitsAvailability = availabilities.stream().anyMatch(availability ->
            fitsAvailabilityWindow(availability, startAt, endAt, slotDurationNanos)
        );

        if (!fitsAvailability) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "O horário está fora da disponibilidade da empresa"
            );
        }
    }

    private boolean fitsAvailabilityWindow(
        Availability availability,
        LocalDateTime startAt,
        LocalDateTime endAt,
        long slotDurationNanos
    ) {
        LocalDateTime windowStart = startAt.toLocalDate().atTime(availability.getStartTime());
        LocalDateTime windowEnd = startAt.toLocalDate().atTime(availability.getEndTime());

        if (startAt.toLocalDate().isBefore(endAt.toLocalDate())
            || startAt.isBefore(windowStart)
            || endAt.isAfter(windowEnd)) {
            return false;
        }

        // Só aceita inícios na grade retornada pela consulta de horários livres.
        return Duration.between(windowStart, startAt).toNanos() % slotDurationNanos == 0;
    }

    private void ensureNoAppointmentConflict(
        Long companyId,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Long appointmentIdToIgnore
    ) {
        boolean hasConflict = repository.findOverlapping(
                companyId,
                startAt,
                endAt,
                AppointmentStatus.CANCELLED
            )
            .stream()
            .anyMatch(existing -> !existing.getId().equals(appointmentIdToIgnore));

        if (hasConflict) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "O horário já está ocupado"
            );
        }
    }

    private AppointmentResponseDTO convertToDTO(Appointment appointment) {
        return new AppointmentResponseDTO(
            appointment.getId(),
            appointment.getCompany().getId(),
            appointment.getClient().getId(),
            appointment.getOfferedService().getId(),
            appointment.getStartAt(),
            appointment.getEndAt(),
            appointment.getAgreedPrice(),
            appointment.getStatus(),
            appointment.getNote(),
            appointment.getCreatedAt()
        );
    }
}
