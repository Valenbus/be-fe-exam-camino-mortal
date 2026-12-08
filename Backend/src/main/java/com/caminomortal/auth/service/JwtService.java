package com.caminomortal.auth.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Emite y valida tokens JWT (JSON Web Token) firmados con HMAC-SHA.
 *
 * <p>El token es la "llave" que el cliente presenta en cada peticion (cabecera
 * {@code Authorization: Bearer ...}) para demostrar que inicio sesion, sin que el
 * servidor tenga que mantener estado de sesion.</p>
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMs;

    /**
     * @param secret       clave secreta para firmar (debe tener al menos 256 bits)
     * @param expirationMs tiempo de vida del token en milisegundos
     */
    public JwtService(@Value("${app.security.jwt.secret}") String secret,
                      @Value("${app.security.jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Genera un token para un usuario.
     *
     * @param username nombre de usuario (se guarda como "subject")
     * @return el token firmado
     */
    public String generateToken(String username) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(key)
                .compact();
    }

    /**
     * Extrae el nombre de usuario de un token valido.
     *
     * @param token token a leer
     * @return el nombre de usuario
     * @throws io.jsonwebtoken.JwtException si el token es invalido o expiro
     */
    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Indica si un token es valido (firma correcta y no expirado).
     *
     * @param token token a validar
     * @return true si es valido
     */
    public boolean isValid(String token) {
        try {
            extractUsername(token);
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
