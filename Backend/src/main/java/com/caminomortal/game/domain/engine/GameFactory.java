package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.model.Board;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.GameConstants;
import com.caminomortal.game.domain.model.enums.ClanType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Fabrica de partidas (patron Factory). Arma una partida completa: el tablero, los
 * cuatro clanes con sus cuatro luchadores en la aldea de inicio, marcando como bot
 * a todos los clanes salvo el elegido por el jugador humano.
 */
@Component
public class GameFactory {

    private final BoardFactory boardFactory;

    public GameFactory(BoardFactory boardFactory) {
        this.boardFactory = boardFactory;
    }

    /**
     * Crea una nueva partida.
     *
     * @param humanClan tipo de clan que controlara el jugador humano
     * @param maxRounds tope de rondas antes de cerrar por desempate
     * @return la partida lista para el sorteo del destino
     */
    public Game createGame(ClanType humanClan, int maxRounds) {
        Board board = boardFactory.createDefaultBoard();
        List<Clan> clans = new ArrayList<>();

        for (ClanType type : ClanType.values()) {
            List<Fighter> fighters = new ArrayList<>(GameConstants.FIGHTERS_PER_CLAN);
            for (int number = 1; number <= GameConstants.FIGHTERS_PER_CLAN; number++) {
                fighters.add(new Fighter(type.name() + "-" + number, type, number, GameConstants.START_TILE));
            }
            boolean isBot = type != humanClan;
            clans.add(new Clan(type, fighters, GameConstants.INITIAL_LIVES, isBot));
        }

        return new Game(UUID.randomUUID(), board, clans, humanClan, maxRounds);
    }
}
