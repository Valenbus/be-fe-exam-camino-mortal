package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.combat.CombatContext;
import com.caminomortal.game.domain.combat.CombatResult;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.TileType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Pantano de slime: atrapa a quien lo pisa. El luchador queda bloqueado y no puede
 * ser elegido hasta liberarse. Su suerte depende de quien llegue despues:
 *
 * <ul>
 *   <li>Si el pantano esta vacio, el recien llegado queda atrapado.</li>
 *   <li>Si llega un aliado, el recien llegado queda atrapado en su lugar y el
 *       (los) aliado(s) atrapado(s) escapan tirando el dado de camino.</li>
 *   <li>Si llega un enemigo, ambos combaten: el vencedor escapa tirando el dado de
 *       camino y el vencido queda bloqueado esperando otra oportunidad.</li>
 * </ul>
 */
@Component
public class SwampEffect implements TileEffect {

    @Override
    public TileType type() {
        return TileType.SWAMP;
    }

    @Override
    public void apply(TileContext context) {
        Fighter newcomer = context.movingFighter();
        int position = newcomer.getPosition();

        // Ocupantes previos del pantano: luchadores atrapados (distintos del recien llegado).
        List<Fighter> trappedOccupants = context.game().fightersAt(position).stream()
                .filter(f -> f != newcomer && f.isTrapped())
                .toList();

        if (trappedOccupants.isEmpty()) {
            trap(context, newcomer, newcomer.getName() + " queda atrapado en el pantano.");
            return;
        }

        boolean enemyPresent = trappedOccupants.stream()
                .anyMatch(f -> f.getClan() != newcomer.getClan());

        if (!enemyPresent) {
            resolveAllyArrival(context, newcomer, trappedOccupants);
        } else {
            resolveEnemyArrival(context, newcomer, trappedOccupants);
        }
    }

    /**
     * Llega un aliado: el recien llegado queda atrapado y los aliados que estaban
     * atrapados escapan.
     */
    private void resolveAllyArrival(TileContext context, Fighter newcomer, List<Fighter> trappedAllies) {
        trap(context, newcomer, newcomer.getName() + " queda atrapado en lugar de su aliado.");
        for (Fighter ally : trappedAllies) {
            escape(context, ally);
        }
    }

    /**
     * Llega un enemigo: combaten todos los clanes presentes. El clan vencedor escapa
     * (cada luchador tira el dado de camino) y los perdedores quedan atrapados.
     */
    private void resolveEnemyArrival(TileContext context, Fighter newcomer, List<Fighter> trappedOccupants) {
        List<Fighter> combatants = new ArrayList<>();
        combatants.add(newcomer);
        combatants.addAll(trappedOccupants);

        Map<ClanType, List<Fighter>> groups = ClanGrouping.byClan(combatants);
        CombatResult result = context.pathCombat().resolve(new CombatContext(
                groups, context.choice().battleDie(), context.dice(), context.events(), context.game().getRound()));

        groups.forEach((clan, fighters) -> {
            for (Fighter fighter : fighters) {
                if (clan == result.winner()) {
                    escape(context, fighter);
                } else {
                    trap(context, fighter, fighter.getName() + " queda atrapado en el pantano tras perder.");
                }
            }
        });
    }

    /** Atrapa a un luchador y publica el evento correspondiente. */
    private void trap(TileContext context, Fighter fighter, String message) {
        fighter.trapInSwamp();
        context.events().publish(GameEvent.builder(GameEventType.SWAMP_TRAP)
                .round(context.game().getRound())
                .clan(fighter.getClan())
                .fighter(fighter.getId())
                .to(fighter.getPosition())
                .message(message)
                .build());
    }

    /** Libera a un luchador y lo hace escapar tirando el dado de camino elegido en el turno. */
    private void escape(TileContext context, Fighter fighter) {
        fighter.freeFromSwamp();
        int steps = context.dice().roll(context.choice().pathDie());
        context.events().publish(GameEvent.builder(GameEventType.SWAMP_ESCAPE)
                .round(context.game().getRound())
                .clan(fighter.getClan())
                .fighter(fighter.getId())
                .dice(steps)
                .message(fighter.getName() + " escapa del pantano avanzando " + steps + " casillas.")
                .build());
        context.mover().moveAndResolve(context.game(), fighter, steps, context.choice(), context.events());
    }
}
