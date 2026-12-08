package com.caminomortal.common.exception;

/**
 * Se lanza al registrar un usuario cuyo nombre ya existe (debe ser unico).
 */
public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(String message) {
        super(message);
    }
}
