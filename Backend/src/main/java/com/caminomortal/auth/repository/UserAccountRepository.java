package com.caminomortal.auth.repository;

import com.caminomortal.auth.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de cuentas de usuario sobre la base de datos H2 (patron Repository,
 * provisto por Spring Data JPA).
 */
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    /**
     * Busca un usuario por su nombre.
     *
     * @param username nombre de usuario
     * @return el usuario, si existe
     */
    Optional<UserAccount> findByUsername(String username);

    /**
     * Indica si ya existe un usuario con ese nombre (para garantizar unicidad).
     *
     * @param username nombre de usuario
     * @return true si ya existe
     */
    boolean existsByUsername(String username);
}
