package com.caminomortal.common.exception;

/**
 * Se lanza cuando se intenta una jugada invalida: no es el turno del clan, el
 * luchador no existe o esta atrapado, o la partida ya termino.
 */
public class IllegalMoveException extends RuntimeException {

    public IllegalMoveException(String message) {
        super(message);
    }
}
