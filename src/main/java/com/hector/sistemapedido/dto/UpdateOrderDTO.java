package com.hector.sistemapedido.dto;

import com.hector.sistemapedido.model.Client;
import com.hector.sistemapedido.model.Order;
import com.hector.sistemapedido.model.Product;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record UpdateOrderDTO(LocalDate date, float total, Client client) {
}
