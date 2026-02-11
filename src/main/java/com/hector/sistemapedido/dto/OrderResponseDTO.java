package com.hector.sistemapedido.dto;

import com.hector.sistemapedido.model.Client;

import java.time.LocalDate;

public record OrderResponseDTO(Long id, LocalDate date, float total, Client client) {
}
