package com.hector.sistemaagendamento.dto;

import com.hector.sistemaagendamento.model.User.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateUserDTO(
        @NotBlank(message = "Name cannot be blank")
        String name,
        
        @NotBlank(message = "Email cannot be blank")
        @Email(message = "Email must be valid")
        String email,
        
        @NotNull(message = "User type cannot be null")
        UserType type
) {
}
