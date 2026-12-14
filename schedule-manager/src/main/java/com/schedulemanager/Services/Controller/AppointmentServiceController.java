package com.schedulemanager.Services.Controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.schedulemanager.Services.DTO.AppointmentServiceRequestDTO;
import com.schedulemanager.Services.DTO.AppointmentServiceResponseDTO;
import com.schedulemanager.Services.Service.AppointmentServiceService;

@RestController
@RequestMapping("/api/appointment-services")
public class AppointmentServiceController {

    private final AppointmentServiceService appointmentService;

    public AppointmentServiceController(AppointmentServiceService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentServiceResponseDTO create(
        @Valid @RequestBody AppointmentServiceRequestDTO request
    ) {
        return appointmentService.create(request);
    }

    @GetMapping("/{id}")
    public AppointmentServiceResponseDTO findById(@PathVariable Long id) {
        return appointmentService.findById(id);
    }

    @GetMapping
    public List<AppointmentServiceResponseDTO> findAll() {
        return appointmentService.findAll();
    }

    @PutMapping("/{id}")
    public AppointmentServiceResponseDTO update(
        @PathVariable Long id,
        @Valid @RequestBody AppointmentServiceRequestDTO request
    ) {
        return appointmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        appointmentService.delete(id);
    }
}
