package com.caminomortal.auth.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Peticion de inicio de sesion.
 *
 * @param username nombre de usuario
 * @param password contraseña
 */
public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password) {
}
