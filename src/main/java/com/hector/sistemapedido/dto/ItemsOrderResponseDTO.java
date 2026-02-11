package com.hector.sistemapedido.dto;

import com.hector.sistemapedido.model.Order;
import com.hector.sistemapedido.model.Product;
import jakarta.validation.constraints.NotBlank;

public record ItemsOrderResponseDTO(Long id,
                                    @NotBlank(message = "amount cannot null")
                                    int amount,
                                    @NotBlank(message = "price cannot null")
                                    float unitPrice,
                                    @NotBlank(message = "product cannot null")
                                    Product product,
                                    @NotBlank(message = "Order cannot null")
                                    Order order) {
}
