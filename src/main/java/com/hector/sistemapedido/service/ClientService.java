package com.hector.sistemapedido.service;

import com.hector.sistemapedido.dto.UpdateClientDTO;
import com.hector.sistemapedido.model.Client;
import com.hector.sistemapedido.repository.ClientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {
    private static final Logger logger=
            LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository repository;

    public ClientService(ClientRepository repository){
        this.repository = repository;
    }






    public Client save(UpdateClientDTO dto){
        logger.info("Creating new user wiyh email: {}", dto.email());
        Client client = new Client(dto.name(), dto.email());
        return repository.save(client);
    }




    public Client findById(Long id){
        logger.info("Fetching user with id: {}", id);
        return repository.findById(id).orElseThrow(()-> new RuntimeException("Usr not found"));
    }






    public Client update(UpdateClientDTO dto, Long id){
        logger.info("Updating user with id: {}", id);
        Client client = repository.findById(id)
                .orElseThrow(()-> new RuntimeException("user not found"));
        client.setName(dto.name());
        client.setEmail(dto.email());
        return repository.save(client);
    }

    public List<Client> listAllClients(){
        logger.info("finding all clients");
        return repository.findAll();
    }

    public void deleteUserById(Long id){
        logger.info("deleting...");
        if(!repository.existsById(id)){
            throw new RuntimeException("Client not fount");
        }
        repository.deleteById(id);
    }

}
