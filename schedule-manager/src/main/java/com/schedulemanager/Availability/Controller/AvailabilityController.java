package com.schedulemanager.Availability.Controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.schedulemanager.Availability.DTO.AvailabilityRequestDTO;
import com.schedulemanager.Availability.DTO.AvailabilityResponseDTO;
import com.schedulemanager.Availability.DTO.AvailableSlotResponseDTO;
import com.schedulemanager.Availability.Service.AvailabilityService;

// Expõe as rotas HTTP e delega as operações de dados e regras ao service.
@RestController
@RequestMapping("/api/availabilities")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AvailabilityResponseDTO create(@Valid @RequestBody AvailabilityRequestDTO request) {
        return availabilityService.create(request);
    }

    @GetMapping("/{id}")
    public AvailabilityResponseDTO findById(@PathVariable Long id) {
        return availabilityService.findById(id);
    }

    @GetMapping
    public List<AvailabilityResponseDTO> findAll() {
        return availabilityService.findAll();
    }

    // Exemplo: /api/availabilities/available-slots?companyId=1&serviceId=2&date=2026-12-15
    @GetMapping("/available-slots")
    public List<AvailableSlotResponseDTO> findAvailableSlots(
        @RequestParam Long companyId,
        @RequestParam Long serviceId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return availabilityService.findAvailableSlots(companyId, serviceId, date);
    }

    @PutMapping("/{id}")
    public AvailabilityResponseDTO update(
        @PathVariable Long id,
        @Valid @RequestBody AvailabilityRequestDTO request
    ) {
        return availabilityService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        availabilityService.delete(id);
    }
}
