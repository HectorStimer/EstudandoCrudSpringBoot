package com.hector.sistemaagendamento.dto;

import com.hector.sistemaagendamento.model.User.UserType;

public record UserResponseDTO(Long id, String name, String email, UserType type) {
}
