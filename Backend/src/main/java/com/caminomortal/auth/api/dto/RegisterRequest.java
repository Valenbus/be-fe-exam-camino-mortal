package com.caminomortal.auth.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Peticion de registro de un nuevo usuario.
 *
 * @param username nombre de usuario (unico, 3 a 50 caracteres)
 * @param password contraseña (minimo 6 caracteres)
 */
public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Size(min = 6, max = 100) String password) {
}
