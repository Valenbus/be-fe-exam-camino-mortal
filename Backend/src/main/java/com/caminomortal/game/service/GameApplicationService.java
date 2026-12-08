package com.caminomortal.game.service;

import com.caminomortal.common.exception.GameAccessDeniedException;
import com.caminomortal.common.exception.GameNotFoundException;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.engine.GameEngine;
import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.session.GameSession;
import com.caminomortal.game.session.GameSessionRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Servicio de aplicacion: frontera entre la capa web y el motor del juego.
 *
 * <p>Coordina la creacion de partidas, la ejecucion de turnos y el control de
 * acceso (cada partida pertenece al usuario que la creo), delegando todas las
 * reglas en el dominio.</p>
 */
@Service
public class GameApplicationService {

    private final GameEngine gameEngine;
    private final GameSessionRegistry registry;
    private final int maxRounds;

    public GameApplicationService(GameEngine gameEngine,
                                  GameSessionRegistry registry,
                                  @Value("${app.game.max-rounds:200}") int maxRounds) {
        this.gameEngine = gameEngine;
        this.registry = registry;
        this.maxRounds = maxRounds;
    }

    /**
     * Crea una partida nueva para un usuario, ejecuta el sorteo del destino y los
     * turnos iniciales de los bots hasta que le toque al jugador.
     *
     * @param humanClan clan elegido por el jugador
     * @param username  usuario propietario
     * @return la sesion creada
     */
    public GameSession createGame(ClanType humanClan, String username) {
        InMemoryGameEventLog log = new InMemoryGameEventLog();
        Game game = gameEngine.createAndStart(humanClan, maxRounds, log);
        GameSession session = new GameSession(game, username, log.getEvents());
        registry.save(session);
        return session;
    }

    /**
     * Devuelve una partida verificando que pertenezca al usuario solicitante.
     *
     * @param gameId   id de la partida
     * @param username usuario solicitante
     * @return la sesion
     * @throws GameNotFoundException     si la partida no existe
     * @throws GameAccessDeniedException si la partida no pertenece al usuario
     */
    public GameSession getGame(UUID gameId, String username) {
        GameSession session = registry.find(gameId)
                .orElseThrow(() -> new GameNotFoundException("No existe la partida: " + gameId));
        if (!session.getOwnerUsername().equals(username)) {
            throw new GameAccessDeniedException("La partida no pertenece al usuario.");
        }
        return session;
    }

    /**
     * Procesa el turno del jugador: mueve el luchador elegido y deja jugar a los bots.
     *
     * @param gameId    id de la partida
     * @param fighterId id del luchador elegido
     * @param username  usuario solicitante
     * @return la sesion actualizada (con los eventos de la ronda)
     */
    public GameSession submitTurn(UUID gameId, String fighterId, DiceChoice choice, String username) {
        GameSession session = getGame(gameId, username);
        InMemoryGameEventLog log = new InMemoryGameEventLog();
        gameEngine.processHumanTurn(session.getGame(), fighterId, choice, log);
        session.setLastEvents(log.getEvents());
        registry.save(session);
        return session;
    }
}
