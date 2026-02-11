package com.hector.sistemapedido.controller;

import com.hector.sistemapedido.dto.ClientResponseDTO;
import com.hector.sistemapedido.dto.UpdateClientDTO;
import com.hector.sistemapedido.model.Client;
import com.hector.sistemapedido.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clients")
public class ClientController {
    private final ClientService service;


    public ClientController(ClientService service){
        this.service=service;
    }

    @PostMapping("/create")
    public ResponseEntity<ClientResponseDTO> create(@Valid @RequestBody UpdateClientDTO dto){
        Client client = service.save(dto);
        ClientResponseDTO response = new ClientResponseDTO(
                client.getId(),
                client.getName(),
                client.getEmail()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.deleteUserById(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientResponseDTO> update(@PathVariable Long id, @RequestBody UpdateClientDTO dto){
        Client client = service.update(dto, id);
        ClientResponseDTO response = new ClientResponseDTO(client.getId(), client.getName(), client.getEmail());
        return ResponseEntity.ok(response);
    }





}
