package com.caminomortal.game.session;

import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registro en memoria de las partidas en curso.
 *
 * <p>Decision de diseño: el grafo de la partida es un conjunto mutable y muy
 * interconectado; mantenerlo en memoria conserva el dominio como POJO puro
 * (sin anotaciones JPA), lo que favorece la testeabilidad y la separacion de
 * responsabilidades. La base de datos H2 se usa para persistir los usuarios.</p>
 *
 * <p>Usa {@link ConcurrentHashMap} para soportar varias partidas en paralelo.</p>
 */
@Service
public class GameSessionRegistry {

    private final ConcurrentHashMap<UUID, GameSession> sessions = new ConcurrentHashMap<>();

    /**
     * Guarda o reemplaza una sesion de partida.
     *
     * @param session sesion a guardar
     */
    public void save(GameSession session) {
        sessions.put(session.getGame().getId(), session);
    }

    /**
     * Busca una partida por su identificador.
     *
     * @param gameId id de la partida
     * @return la sesion, si existe
     */
    public Optional<GameSession> find(UUID gameId) {
        return Optional.ofNullable(sessions.get(gameId));
    }
}
