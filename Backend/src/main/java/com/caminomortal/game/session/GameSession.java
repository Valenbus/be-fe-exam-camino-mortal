package com.caminomortal.game.session;

import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.model.Game;

import java.util.List;

/**
 * Una partida en curso junto con su metadato de sesion: a que usuario pertenece y
 * los eventos de la ultima ronda jugada (para devolverlos al frontend).
 *
 * <p>Vive en memoria dentro de {@link GameSessionRegistry}. La logica del juego
 * (el {@link Game}) se mantiene como POJO puro, ajeno a esta envoltura.</p>
 */
public class GameSession {

    private final Game game;
    private final String ownerUsername;
    private List<GameEvent> lastEvents;

    /**
     * @param game          la partida
     * @param ownerUsername usuario propietario
     * @param lastEvents    eventos de la ultima ronda
     */
    public GameSession(Game game, String ownerUsername, List<GameEvent> lastEvents) {
        this.game = game;
        this.ownerUsername = ownerUsername;
        this.lastEvents = lastEvents;
    }

    public Game getGame() {
        return game;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public List<GameEvent> getLastEvents() {
        return lastEvents;
    }

    public void setLastEvents(List<GameEvent> lastEvents) {
        this.lastEvents = lastEvents;
    }
}
