package com.upiiz.ejercicio_07.aut.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(@NotBlank(message = "El username es obligatorio")
                              @Size(max = 50, message = "El username admite máximo 50 caracteres")
                              String username,

                              @NotBlank(message = "La contraseña es obligatoria")
                              @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
                              String password
) {
}
