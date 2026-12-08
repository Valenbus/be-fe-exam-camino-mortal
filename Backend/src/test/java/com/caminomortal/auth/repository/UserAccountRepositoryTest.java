package com.caminomortal.auth.repository;

import com.caminomortal.auth.domain.UserAccount;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Prueba de integracion del repositorio contra H2 (slice @DataJpaTest).
 */
@DataJpaTest
class UserAccountRepositoryTest {

    @Autowired
    private UserAccountRepository repository;

    @Test
    void savesAndFindsByUsername() {
        repository.save(new UserAccount("valentina", "hash"));

        assertThat(repository.findByUsername("valentina")).isPresent();
        assertThat(repository.existsByUsername("valentina")).isTrue();
        assertThat(repository.existsByUsername("fantasma")).isFalse();
    }

    @Test
    void enforcesUniqueUsername() {
        repository.saveAndFlush(new UserAccount("valentina", "hash1"));

        assertThatThrownBy(() -> repository.saveAndFlush(new UserAccount("valentina", "hash2")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
