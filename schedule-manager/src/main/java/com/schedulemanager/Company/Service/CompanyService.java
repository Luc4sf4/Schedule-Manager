package com.schedulemanager.Company.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.schedulemanager.Company.DTO.CompanyRequestDTO;
import com.schedulemanager.Company.DTO.CompanyResponseDTO;
import com.schedulemanager.Company.Entity.Company;
import com.schedulemanager.Company.Repository.ComapanyRepository;

@Service
public class CompanyService {


    @Autowired
    private ComapanyRepository repository;

    // Recebe os dados da nova empresa e retorna a resposta da criação.
    public CompanyResponseDTO create(CompanyRequestDTO dto) {
        // Converte os dados da requisição para uma entidade Company.
        Company company = convertToEntity(dto);
        // Salva a entidade no banco e guarda a versão persistida, incluindo o ID gerado.
        Company savedCompany = repository.save(company);
        // Converte a entidade salva para o DTO de resposta e o retorna.
        return convertToDTO(savedCompany);
    }

    public CompanyResponseDTO findById(Long id) {
    Company company = repository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Empresa não encontrada"
        ));

    return convertToDTO(company);
}

    public List<CompanyResponseDTO> findAll(){
        return repository.findAll()
        .stream()
        .map(this:: convertToDTO)
        .toList();
    }

    public Company convertToEntity(CompanyRequestDTO dto){
        Company company = new Company();
        company.setNote(dto.note());
        return company;

    }

    public CompanyResponseDTO convertToDTO(Company company){
        return new CompanyResponseDTO(
            company.getId(),
            company.getNote(),
            company.getActive(),
            company.getCreatedAt()
            
        );

    }

}
