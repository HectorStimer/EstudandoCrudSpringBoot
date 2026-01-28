package com.hector.sistemaagendamento.dto;

import com.hector.sistemaagendamento.model.User;
import com.hector.sistemaagendamento.model.User.UserType;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponseDTO(
        Long id,
        LocalDate date,
        LocalTime hour,
        Long clientId,
        Long providerId) {
}
