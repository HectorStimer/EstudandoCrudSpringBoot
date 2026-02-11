package com.hector.sistemapedido.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record UpdateClientDTO(@NotBlank(message = "name cannot be blank") String name,
                              @NotBlank(message = "Email cannot be blank")
                              @Email(message = "Email must be valid")
                              String email) {
}
