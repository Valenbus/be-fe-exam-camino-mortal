package com.caminomortal.common.exception;

/**
 * Se lanza cuando un usuario intenta operar sobre una partida que no le pertenece.
 */
public class GameAccessDeniedException extends RuntimeException {

    public GameAccessDeniedException(String message) {
        super(message);
    }
}
