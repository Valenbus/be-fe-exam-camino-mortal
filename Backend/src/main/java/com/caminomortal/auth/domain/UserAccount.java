package com.caminomortal.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Cuenta de usuario registrada. Es la unica entidad persistida en la base de datos
 * H2: ninguna alma puede escribir su nombre en la leyenda sin registrarse primero.
 *
 * <p>La contraseña nunca se guarda en claro: se almacena su hash BCrypt.</p>
 */
@Entity
@Table(name = "user_account")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private Instant createdAt;

    /** Constructor requerido por JPA. */
    protected UserAccount() {
    }

    /**
     * @param username     nombre de usuario unico
     * @param passwordHash hash BCrypt de la contraseña
     */
    public UserAccount(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
