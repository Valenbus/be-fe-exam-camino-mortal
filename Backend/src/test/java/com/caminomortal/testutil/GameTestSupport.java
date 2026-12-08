package com.caminomortal.testutil;

import com.caminomortal.game.domain.combat.PathCombatResolver;
import com.caminomortal.game.domain.combat.WardenDuelResolver;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.engine.BoardFactory;
import com.caminomortal.game.domain.engine.GameFactory;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.tile.Mover;
import com.caminomortal.game.domain.tile.TileContext;

/**
 * Utilidades compartidas por los tests de dominio para construir partidas y
 * contextos de casilla.
 */
public final class GameTestSupport {

    private GameTestSupport() {
    }

    /** Crea una partida estandar (4 clanes, 4 luchadores cada uno en la aldea). */
    public static Game newGame(ClanType humanClan) {
        return new GameFactory(new BoardFactory()).createGame(humanClan, 200);
    }

    /** Ubica un luchador en una casilla, registrando desde donde "llego". */
    public static Fighter place(Game game, String fighterId, int position, int arrivedFrom) {
        Fighter fighter = game.fighterById(fighterId).orElseThrow();
        fighter.setPosition(position);
        fighter.setArrivedFrom(arrivedFrom);
        return fighter;
    }

    /**
     * Construye un contexto de casilla con resolutores reales, un mover dado y los
     * dados por defecto.
     */
    public static TileContext context(Game game, Fighter movingFighter, DiceRoller dice,
                                      GameEventSink events, Mover mover) {
        return context(game, movingFighter, dice, events, mover, DiceChoice.DEFAULT);
    }

    /** Construye un contexto de casilla con resolutores reales, un mover y una eleccion de dados dada. */
    public static TileContext context(Game game, Fighter movingFighter, DiceRoller dice,
                                      GameEventSink events, Mover mover, DiceChoice choice) {
        return new TileContext(game, movingFighter, dice, events,
                new PathCombatResolver(), new WardenDuelResolver(), mover, choice);
    }
}
