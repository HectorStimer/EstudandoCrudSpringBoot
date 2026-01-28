package com.hector.sistemaagendamento.controller;

import com.hector.sistemaagendamento.Service.UserService;
import com.hector.sistemaagendamento.dto.CreateUserDTO;
import com.hector.sistemaagendamento.dto.UpdateUserDTO;
import com.hector.sistemaagendamento.dto.UserResponseDTO;
import com.hector.sistemaagendamento.model.User;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {


    private final UserService service;

    public UserController(UserService service){
        this.service=service;
    }



    @PostMapping
    public ResponseEntity<UserResponseDTO> create(@Valid @RequestBody CreateUserDTO dto){
        User user = service.save(dto);
        UserResponseDTO response = new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getType()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getById(@PathVariable Long id){
        User user = service.getById(id);
        UserResponseDTO response = new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getType()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateUserDTO dto){
        User user = service.update(id, dto);
        UserResponseDTO response = new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getType()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/ListAll")
    public List<User> listUser(){
        return service.listAllUsers();

    }

    @GetMapping("/ListClient")
    public List<User> listClient(){
        return service.listAllClients();
    }

    @GetMapping("/ListProvider")
    public List<User> listProvider(){
        return service.listAllProviders();
    }




}
