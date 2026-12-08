package com.caminomortal.auth.api.dto;

/**
 * Respuesta de autenticacion: el token a usar y el nombre del usuario.
 *
 * @param token    token JWT a enviar en la cabecera Authorization
 * @param username nombre del usuario autenticado
 */
public record AuthResponse(String token, String username) {
}
