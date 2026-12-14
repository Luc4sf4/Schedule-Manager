package com.schedulemanager.Services.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.schedulemanager.Appointment.Repository.AppointmentRepository;
import com.schedulemanager.Company.Entity.Company;
import com.schedulemanager.Company.Repository.ComapanyRepository;
import com.schedulemanager.Services.DTO.AppointmentServiceRequestDTO;
import com.schedulemanager.Services.DTO.AppointmentServiceResponseDTO;
import com.schedulemanager.Services.Entity.AppointmentService;
import com.schedulemanager.Services.Repository.AppointmentServiceRepository;

@Service
public class AppointmentServiceService {

    private final AppointmentServiceRepository repository;
    private final ComapanyRepository companyRepository;
    private final AppointmentRepository appointmentRepository;

    public AppointmentServiceService(
        AppointmentServiceRepository repository,
        ComapanyRepository companyRepository,
        AppointmentRepository appointmentRepository
    ) {
        this.repository = repository;
        this.companyRepository = companyRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public AppointmentServiceResponseDTO create(AppointmentServiceRequestDTO request) {
        AppointmentService appointmentService = new AppointmentService();
        updateFields(appointmentService, request, getActiveCompanyById(request.companyId()));
        return convertToDTO(repository.save(appointmentService));
    }

    public AppointmentServiceResponseDTO findById(Long id) {
        return convertToDTO(getEntityById(id));
    }

    public List<AppointmentServiceResponseDTO> findAll() {
        return repository.findAll()
            .stream()
            .map(this::convertToDTO)
            .toList();
    }

    public AppointmentServiceResponseDTO update(Long id, AppointmentServiceRequestDTO request) {
        AppointmentService appointmentService = getEntityById(id);
        updateFields(appointmentService, request, getActiveCompanyById(request.companyId()));
        return convertToDTO(repository.save(appointmentService));
    }

    public void delete(Long id) {
        AppointmentService appointmentService = getEntityById(id);
        // Desativar preserva a referência usada por agendamentos existentes.
        appointmentService.setActive(false);
        repository.save(appointmentService);
    }

    private AppointmentService getEntityById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Serviço não encontrado"
            ));
    }

    private Company getActiveCompanyById(Long id) {
        Company company = companyRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Empresa não encontrada"
            ));

        if (!Boolean.TRUE.equals(company.getActive())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Não é possível cadastrar serviço para empresa inativa"
            );
        }

        return company;
    }

    private void updateFields(
        AppointmentService appointmentService,
        AppointmentServiceRequestDTO request,
        Company company
    ) {
        if (appointmentService.getId() != null
            && appointmentService.getCompany() != null
            && !appointmentService.getCompany().getId().equals(company.getId())
            && appointmentRepository.existsByOfferedService_Id(appointmentService.getId())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Não é possível transferir um serviço que já foi usado em agendamentos"
            );
        }

        appointmentService.setCompany(company);
        appointmentService.setName(request.name());
        appointmentService.setDescription(request.description());
        appointmentService.setPrice(request.price());
        appointmentService.setDurationMinutes(request.durationMinutes());
        appointmentService.setActive(request.active());
    }

    private AppointmentServiceResponseDTO convertToDTO(AppointmentService appointmentService) {
        return new AppointmentServiceResponseDTO(
            appointmentService.getId(),
            appointmentService.getCompany().getId(),
            appointmentService.getName(),
            appointmentService.getDescription(),
            appointmentService.getPrice(),
            appointmentService.getDurationMinutes(),
            appointmentService.getActive(),
            appointmentService.getCreatedAt()
        );
    }
}
