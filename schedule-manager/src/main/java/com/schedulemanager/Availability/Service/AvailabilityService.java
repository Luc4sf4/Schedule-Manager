package com.schedulemanager.Availability.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TreeSet;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.schedulemanager.Appointment.Entity.Appointment;
import com.schedulemanager.Appointment.Entity.AppointmentStatus;
import com.schedulemanager.Appointment.Repository.AppointmentRepository;
import com.schedulemanager.Availability.DTO.AvailableSlotResponseDTO;
import com.schedulemanager.Availability.DTO.AvailabilityRequestDTO;
import com.schedulemanager.Availability.DTO.AvailabilityResponseDTO;
import com.schedulemanager.Availability.Entity.Availability;
import com.schedulemanager.Availability.Repository.AvailabilityRepository;
import com.schedulemanager.Company.Entity.Company;
import com.schedulemanager.Company.Repository.ComapanyRepository;
import com.schedulemanager.Services.Entity.AppointmentService;
import com.schedulemanager.Services.Repository.AppointmentServiceRepository;

@Service
public class AvailabilityService {

    private final AvailabilityRepository repository;
    private final ComapanyRepository companyRepository;
    private final AppointmentServiceRepository serviceRepository;
    private final AppointmentRepository appointmentRepository;

    public AvailabilityService(
        AvailabilityRepository repository,
        ComapanyRepository companyRepository,
        AppointmentServiceRepository serviceRepository,
        AppointmentRepository appointmentRepository
    ) {
        this.repository = repository;
        this.companyRepository = companyRepository;
        this.serviceRepository = serviceRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public AvailabilityResponseDTO create(AvailabilityRequestDTO request) {
        Availability availability = new Availability();
        copyRequestFields(request, availability);
        return convertToDTO(repository.save(availability));
    }

    public AvailabilityResponseDTO findById(Long id) {
        return convertToDTO(getEntityById(id));
    }

    public List<AvailabilityResponseDTO> findAll() {
        return repository.findAll()
            .stream()
            .map(this::convertToDTO)
            .toList();
    }

    public List<AvailableSlotResponseDTO> findAvailableSlots(
        Long companyId,
        Long serviceId,
        LocalDate date
    ) {
        Company company = companyRepository.findById(companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Empresa não encontrada"
            ));
        if (!Boolean.TRUE.equals(company.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empresa inativa");
        }

        AppointmentService offeredService = serviceRepository
            .findByIdAndCompany_IdAndActiveTrue(serviceId, companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Serviço ativo não encontrado para esta empresa"
            ));

        if (date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "A data consultada não pode estar no passado"
            );
        }

        Integer configuredDuration = offeredService.getDurationMinutes();
        if (configuredDuration == null || configuredDuration <= 0 || configuredDuration > 1440) {
            throw new IllegalStateException("A duração do serviço precisa ser positiva");
        }
        int durationMinutes = configuredDuration;

        DayOfWeek dayOfWeek = date.getDayOfWeek();
        List<Availability> availabilities =
            repository.findAllByCompany_IdAndDayOfWeekAndActiveTrue(companyId, dayOfWeek);
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        List<Appointment> existingAppointments = appointmentRepository.findOverlapping(
            companyId,
            dayStart,
            dayEnd,
            AppointmentStatus.CANCELLED
        );

        // TreeSet elimina horários duplicados se os intervalos de disponibilidade se sobrepuserem.
        TreeSet<LocalDateTime> availableStarts = new TreeSet<>();
        LocalDateTime now = LocalDateTime.now();

        for (Availability availability : availabilities) {
            LocalDateTime windowStart = date.atTime(availability.getStartTime());
            LocalDateTime windowEnd = date.atTime(availability.getEndTime());

            for (
                LocalDateTime slotStart = windowStart;
                !slotStart.plusMinutes(durationMinutes).isAfter(windowEnd);
                slotStart = slotStart.plusMinutes(durationMinutes)
            ) {
                LocalDateTime slotEnd = slotStart.plusMinutes(durationMinutes);
                if (!slotStart.isAfter(now) || overlaps(slotStart, slotEnd, existingAppointments)) {
                    continue;
                }
                availableStarts.add(slotStart);
            }
        }

        return availableStarts.stream()
            .map(startAt -> new AvailableSlotResponseDTO(
                startAt,
                startAt.plusMinutes(durationMinutes)
            ))
            .toList();
    }

    public AvailabilityResponseDTO update(Long id, AvailabilityRequestDTO request) {
        Availability availability = getEntityById(id);
        copyRequestFields(request, availability);
        return convertToDTO(repository.save(availability));
    }

    public void delete(Long id) {
        repository.delete(getEntityById(id));
    }

    // Centraliza a busca para que leitura, atualização e exclusão retornem o mesmo 404.
    private Availability getEntityById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Disponibilidade não encontrada"
            ));
    }

    // Impede associar a disponibilidade a uma empresa inexistente.
    private Company getCompanyById(Long companyId) {
        return companyRepository.findById(companyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Empresa não encontrada"
            ));
    }

    private boolean overlaps(
        LocalDateTime slotStart,
        LocalDateTime slotEnd,
        List<Appointment> appointments
    ) {
        return appointments.stream().anyMatch(appointment ->
            slotStart.isBefore(appointment.getEndAt())
                && slotEnd.isAfter(appointment.getStartAt())
        );
    }

    // Mantém criação e atualização sincronizadas com os mesmos campos editáveis.
    private void copyRequestFields(AvailabilityRequestDTO request, Availability availability) {
        availability.setCompany(getCompanyById(request.companyId()));
        availability.setDayOfWeek(request.dayOfWeek());
        availability.setStartTime(request.startTime());
        availability.setEndTime(request.endTime());
        availability.setActive(request.active());
    }

    private AvailabilityResponseDTO convertToDTO(Availability availability) {
        return new AvailabilityResponseDTO(
            availability.getId(),
            availability.getCompany().getId(),
            availability.getDayOfWeek(),
            availability.getStartTime(),
            availability.getEndTime(),
            availability.getActive(),
            availability.getCreatedAt()
        );
    }
}
