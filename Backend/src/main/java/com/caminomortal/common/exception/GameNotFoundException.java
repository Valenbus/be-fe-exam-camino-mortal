package com.caminomortal.common.exception;

/**
 * Se lanza cuando se solicita una partida que no existe en el registro de sesiones.
 */
public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(String message) {
        super(message);
    }
}
