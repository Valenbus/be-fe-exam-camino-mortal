package com.caminomortal.auth.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "clave-secreta-de-prueba-con-mas-de-256-bits-camino-mortal";

    private final JwtService jwtService = new JwtService(SECRET, 3_600_000L);

    @Test
    void generatesAndReadsUsername() {
        String token = jwtService.generateToken("valentina");
        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("valentina");
        assertThat(jwtService.isValid(token)).isTrue();
    }

    @Test
    void rejectsMalformedToken() {
        assertThat(jwtService.isValid("esto-no-es-un-token")).isFalse();
        assertThatThrownBy(() -> jwtService.extractUsername("token.invalido.xyz"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void rejectsExpiredToken() {
        JwtService expiredIssuer = new JwtService(SECRET, -1_000L); // ya nace expirado
        String token = expiredIssuer.generateToken("valentina");
        assertThat(jwtService.isValid(token)).isFalse();
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        JwtService otherIssuer = new JwtService(
                "otra-clave-secreta-distinta-de-256-bits-camino-mortal-2026", 3_600_000L);
        String token = otherIssuer.generateToken("valentina");
        assertThat(jwtService.isValid(token)).isFalse();
    }
}
