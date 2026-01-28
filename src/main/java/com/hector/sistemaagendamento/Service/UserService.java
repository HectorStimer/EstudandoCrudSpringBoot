package com.hector.sistemaagendamento.Service;

import com.hector.sistemaagendamento.dto.CreateUserDTO;
import com.hector.sistemaagendamento.dto.UpdateUserDTO;
import com.hector.sistemaagendamento.exception.ResourceNotFoundException;
import com.hector.sistemaagendamento.model.User;
import com.hector.sistemaagendamento.model.User.UserType;
import com.hector.sistemaagendamento.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    private final UserRepository repository;

    public UserService(UserRepository repository){
        this.repository = repository;
    }

    public User save(CreateUserDTO dto){
        logger.info("Creating new user with email: {}", dto.email());
        User user = new User(dto.name(), dto.email(), dto.type());
        return repository.save(user);
    }

    public User findById(Long id){
        logger.info("Fetching user with id: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public void deleteUserById(Long id){
        logger.info("Deleting user with id: {}", id);
        if(!repository.existsById(id)){
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        repository.deleteById(id);
    }

    public User update(Long id, UpdateUserDTO dto){
        logger.info("Updating user with id: {}", id);
        User user = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setName(dto.name());
        user.setEmail(dto.email());
        return repository.save(user);
    }

    public List<User> listAllClients(){
        logger.info("Fetching all clients");
        return repository.findAllByType(UserType.CLIENT);
    }

    public List<User> listAllProviders(){
        logger.info("Fetching all providers");
        return repository.findAllByType(UserType.PROVIDER);
    }

    public List<User> listAllUsers(){
        logger.info("Fetching all users");
        return repository.findAll();
    }

}
