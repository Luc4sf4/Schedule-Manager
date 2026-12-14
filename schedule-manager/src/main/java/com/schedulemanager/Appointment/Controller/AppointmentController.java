package com.schedulemanager.Appointment.Controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.schedulemanager.Appointment.DTO.AppointmentRequestDTO;
import com.schedulemanager.Appointment.DTO.AppointmentResponseDTO;
import com.schedulemanager.Appointment.DTO.AppointmentStatusRequestDTO;
import com.schedulemanager.Appointment.Service.AppointmentService;

// Expõe as rotas HTTP e delega validação de relações e persistência ao service.
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponseDTO create(@Valid @RequestBody AppointmentRequestDTO request) {
        return appointmentService.create(request);
    }

    @GetMapping("/{id}")
    public AppointmentResponseDTO findById(@PathVariable Long id) {
        return appointmentService.findById(id);
    }

    @GetMapping
    public List<AppointmentResponseDTO> findAll() {
        return appointmentService.findAll();
    }

    @PutMapping("/{id}")
    public AppointmentResponseDTO update(
        @PathVariable Long id,
        @Valid @RequestBody AppointmentRequestDTO request
    ) {
        return appointmentService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public AppointmentResponseDTO updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody AppointmentStatusRequestDTO request
    ) {
        return appointmentService.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        appointmentService.delete(id);
    }
}
