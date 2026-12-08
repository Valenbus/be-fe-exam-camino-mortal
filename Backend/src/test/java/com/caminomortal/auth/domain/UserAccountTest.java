package com.caminomortal.auth.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba unitaria del POJO de dominio {@link UserAccount}: verifica que el
 * constructor inicializa el estado y que todos los getters lo exponen.
 */
class UserAccountTest {

    @Test
    void constructorInitializesUsernameHashAndTimestamp() {
        Instant before = Instant.now();

        UserAccount user = new UserAccount("valentina", "hash-bcrypt");

        assertThat(user.getUsername()).isEqualTo("valentina");
        assertThat(user.getPasswordHash()).isEqualTo("hash-bcrypt");
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getCreatedAt()).isAfterOrEqualTo(before);
    }

    @Test
    void idIsNullUntilPersisted() {
        UserAccount user = new UserAccount("valentina", "hash-bcrypt");

        assertThat(user.getId()).isNull();
    }
}
