package com.hector.sistemapedido.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateProductDTO(@NotBlank(message = "Name cannot be blank")
                                String name,

                               @NotBlank float price,
                               @NotBlank int stock){
}
