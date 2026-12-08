package com.caminomortal.common.exception;

/**
 * Cuerpo estandar de error que devuelve la API.
 *
 * @param status  codigo HTTP
 * @param error   nombre corto del error
 * @param message descripcion legible
 */
public record ApiErrorResponse(int status, String error, String message) {
}
