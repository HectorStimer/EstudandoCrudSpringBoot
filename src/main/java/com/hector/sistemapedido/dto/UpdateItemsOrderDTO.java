package com.hector.sistemapedido.dto;

import com.hector.sistemapedido.model.Order;
import com.hector.sistemapedido.model.Product;
import jakarta.validation.constraints.NotBlank;

public record UpdateItemsOrderDTO(@NotBlank int amount,
                                  @NotBlank float unitPrice,
                                  @NotBlank Product product,
                                  @NotBlank Order order) {
}
