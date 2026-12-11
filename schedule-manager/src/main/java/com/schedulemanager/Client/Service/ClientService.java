package com.schedulemanager.Client.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.schedulemanager.Client.DTO.ClientRequestDTO;
import com.schedulemanager.Client.DTO.ClientResponseDTO;
import com.schedulemanager.Client.Entity.Client;
import com.schedulemanager.Client.Repository.ClientRepositroy;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Service
@AllArgsConstructor
@NoArgsConstructor
public class ClientService {

    @Autowired
    private ClientRepositroy repositroy;


    public ClientResponseDTO create(ClientRequestDTO dto){
        Client client = converToEntity(dto);

        Client saveClient = repositroy.save(client);

        return converToDTO(saveClient);
        
    }

    public ClientResponseDTO findById(Long id){
        Client client = repositroy.findById(id)
        .orElseThrow( () -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Nenhum cliente encontrado"
        ));

        return converToDTO(client);
    }

    public List<ClientResponseDTO> findAll(){
        return repositroy.findAll()
        .stream()
        .map(this:: converToDTO)
        .toList();
    }

    public Client converToEntity (ClientRequestDTO dto){
        Client client = new Client();
        client.setName(dto.name());
        client.setPhone(dto.phone());
        client.setEmail(dto.mail());
        client.setNote(dto.note());

        return client;
    }

    public ClientResponseDTO converToDTO(Client client){
        return new ClientResponseDTO(
            client.getId(),
            client.getName(),
            client.getPhone(),
            client.getEmail(),
            client.getNote(),
            client.getActive(),
            client.getCreatedAt()
        );
    }
}
