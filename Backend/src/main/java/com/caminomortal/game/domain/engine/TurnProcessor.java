package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.combat.PathCombatResolver;
import com.caminomortal.game.domain.combat.WardenDuelResolver;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.GameConstants;
import com.caminomortal.game.domain.model.enums.TileType;
import com.caminomortal.game.domain.tile.Mover;
import com.caminomortal.game.domain.tile.TileContext;
import com.caminomortal.game.domain.tile.TileEffectRegistry;
import org.springframework.stereotype.Component;

/**
 * Procesa el movimiento de un luchador: tira el dado de camino elegido, lo avanza la
 * cantidad obtenida (reflejando el rebote del End) y desata de inmediato el efecto
 * de la casilla destino.
 *
 * <p>Implementa {@link Mover} para que las casillas que provocan movimientos en
 * cadena (el escape del pantano) reutilicen exactamente esta misma logica.</p>
 */
@Component
public class TurnProcessor implements Mover {

    private final DiceRoller dice;
    private final TileEffectRegistry registry;
    private final PathCombatResolver pathCombat;
    private final WardenDuelResolver wardenDuel;

    public TurnProcessor(DiceRoller dice,
                         TileEffectRegistry registry,
                         PathCombatResolver pathCombat,
                         WardenDuelResolver wardenDuel) {
        this.dice = dice;
        this.registry = registry;
        this.pathCombat = pathCombat;
        this.wardenDuel = wardenDuel;
    }

    /**
     * Ejecuta el turno de un luchador: tira el dado de camino elegido y lo mueve esa
     * cantidad.
     *
     * @param game    partida en curso
     * @param fighter luchador elegido por el lider
     * @param choice  dados elegidos por el clan que juega el turno
     * @param events  sumidero de eventos
     */
    public void executeTurn(Game game, Fighter fighter, DiceChoice choice, GameEventSink events) {
        int steps = dice.roll(choice.pathDie());
        moveAndResolve(game, fighter, steps, choice, events);
    }

    @Override
    public void moveAndResolve(Game game, Fighter fighter, int steps, DiceChoice choice, GameEventSink events) {
        int from = fighter.getPosition();
        int raw = from + steps;
        int target = game.getBoard().reflect(raw);
        fighter.moveTo(target);

        String message = fighter.getName() + " tira " + steps + " y avanza de la casilla " + from
                + " a la " + target + ".";
        if (raw > GameConstants.END_TILE) {
            message = fighter.getName() + " tira " + steps + ", toca el End y rebota hasta la casilla "
                    + target + ".";
        }

        events.publish(GameEvent.builder(GameEventType.MOVE)
                .round(game.getRound())
                .clan(fighter.getClan())
                .fighter(fighter.getId())
                .dice(steps)
                .from(from)
                .to(target)
                .message(message)
                .build());

        TileType tileType = game.getBoard().typeAt(target);
        TileContext context = new TileContext(game, fighter, dice, events, pathCombat, wardenDuel, this, choice);
        registry.effectFor(tileType).apply(context);
    }
}
