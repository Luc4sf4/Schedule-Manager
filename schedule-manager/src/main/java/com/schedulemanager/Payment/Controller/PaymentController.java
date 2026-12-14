package com.schedulemanager.Payment.Controller;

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

import com.schedulemanager.Payment.DTO.PaymentRequestDTO;
import com.schedulemanager.Payment.DTO.PaymentBalanceResponseDTO;
import com.schedulemanager.Payment.DTO.PaymentResponseDTO;
import com.schedulemanager.Payment.Service.PaymentService;

// Expõe o CRUD HTTP e delega regras e persistência ao service.
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponseDTO create(@Valid @RequestBody PaymentRequestDTO request) {
        return paymentService.create(request);
    }

    @GetMapping("/{id}")
    public PaymentResponseDTO findById(@PathVariable Long id) {
        return paymentService.findById(id);
    }

    @GetMapping
    public List<PaymentResponseDTO> findAll() {
        return paymentService.findAll();
    }

    @GetMapping("/appointments/{appointmentId}/balance")
    public PaymentBalanceResponseDTO getBalance(@PathVariable Long appointmentId) {
        return paymentService.getBalance(appointmentId);
    }

    @PutMapping("/{id}")
    public PaymentResponseDTO update(
        @PathVariable Long id,
        @Valid @RequestBody PaymentRequestDTO request
    ) {
        return paymentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        paymentService.delete(id);
    }
}
