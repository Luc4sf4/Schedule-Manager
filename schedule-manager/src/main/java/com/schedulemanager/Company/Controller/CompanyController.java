package com.schedulemanager.Company.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.schedulemanager.Company.DTO.CompanyRequestDTO;
import com.schedulemanager.Company.DTO.CompanyResponseDTO;
import com.schedulemanager.Company.Service.CompanyService;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyResponseDTO create(@RequestBody CompanyRequestDTO request) {
        return companyService.create(request);
    }

    @GetMapping("/{id}")
    public CompanyResponseDTO findById(@PathVariable Long id) {
        return companyService.findById(id);
    }

    @GetMapping
    public List<CompanyResponseDTO> findAll() {
        return companyService.findAll();
    }
}
