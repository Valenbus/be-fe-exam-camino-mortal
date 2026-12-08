package com.caminomortal.config;

import com.caminomortal.common.exception.ApiErrorResponse;
import com.caminomortal.common.exception.GameAccessDeniedException;
import com.caminomortal.common.exception.GameNotFoundException;
import com.caminomortal.common.exception.IllegalMoveException;
import com.caminomortal.common.exception.UsernameTakenException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsUsernameTakenToConflict() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleUsernameTaken(new UsernameTakenException("ya existe"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(409);
    }

    @Test
    void mapsBadCredentialsToUnauthorized() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleBadCredentials(new BadCredentialsException("mal"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void mapsGameNotFoundToNotFound() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleGameNotFound(new GameNotFoundException("no existe"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void mapsAccessDeniedToForbidden() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleAccessDenied(new GameAccessDeniedException("ajena"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void mapsIllegalMoveToBadRequest() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleIllegalMove(new IllegalMoveException("invalido"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void mapsIllegalArgumentToBadRequest() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleIllegalArgument(new IllegalArgumentException("mal argumento"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).isEqualTo("mal argumento");
    }
}
