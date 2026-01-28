package com.hector.sistemaagendamento.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateAppointmentDTO(
        @NotNull(message = "Date cannot be null")
        LocalDate date,
        
        @NotNull(message = "Hour cannot be null")
        LocalTime hour,
        
        @NotNull(message = "Client ID cannot be null")
        Long clientId,
        
        @NotNull(message = "Provider ID cannot be null")
        Long providerId
) {
}
