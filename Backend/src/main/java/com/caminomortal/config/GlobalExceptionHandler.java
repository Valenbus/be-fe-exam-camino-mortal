package com.caminomortal.config;

import com.caminomortal.common.exception.ApiErrorResponse;
import com.caminomortal.common.exception.GameAccessDeniedException;
import com.caminomortal.common.exception.GameNotFoundException;
import com.caminomortal.common.exception.IllegalMoveException;
import com.caminomortal.common.exception.UsernameTakenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Manejador centralizado de errores: traduce las excepciones de dominio y de
 * validacion a respuestas HTTP consistentes, sin que cada controlador tenga que
 * preocuparse por ello.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Nombre de usuario ya en uso -> 409 Conflict. */
    @ExceptionHandler(UsernameTakenException.class)
    public ResponseEntity<ApiErrorResponse> handleUsernameTaken(UsernameTakenException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** Credenciales invalidas -> 401 Unauthorized. */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    /** Partida inexistente -> 404 Not Found. */
    @ExceptionHandler(GameNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleGameNotFound(GameNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /** Acceso a una partida ajena -> 403 Forbidden. */
    @ExceptionHandler(GameAccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(GameAccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    /** Jugada invalida -> 400 Bad Request. */
    @ExceptionHandler(IllegalMoveException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalMove(IllegalMoveException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /** Argumento invalido (por ejemplo, un UUID o clan mal formado) -> 400 Bad Request. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /** Errores de validacion de los DTO -> 400 Bad Request con detalle de campos. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(this::describeFieldError)
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, "Datos invalidos: " + detail);
    }

    private String describeFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String message) {
        ApiErrorResponse body = new ApiErrorResponse(status.value(), status.getReasonPhrase(), message);
        return ResponseEntity.status(status).body(body);
    }
}
