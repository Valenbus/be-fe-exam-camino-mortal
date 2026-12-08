package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.combat.CombatContext;
import com.caminomortal.game.domain.combat.CombatResult;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.TileType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Bosque oscuro: la primera zona de pelea. Si dos clanes distintos coinciden en la
 * misma casilla, estalla el combate y los perdedores son arrastrados hacia atras a
 * la casilla desde donde habia llegado el vencedor.
 */
@Component
public class DarkForestEffect implements TileEffect {

    @Override
    public TileType type() {
        return TileType.DARK_FOREST;
    }

    @Override
    public void apply(TileContext context) {
        int position = context.movingFighter().getPosition();
        Map<ClanType, List<Fighter>> groups = ClanGrouping.byClan(context.game().fightersAt(position));

        // Si hay un solo clan presente, los aliados no se hieren entre si: no hay combate.
        if (groups.size() < 2) {
            return;
        }

        CombatResult result = context.pathCombat().resolve(new CombatContext(
                groups, context.choice().battleDie(), context.dice(), context.events(), context.game().getRound()));

        int retreatTile = winnerArrivalTile(context, groups, result.winner());

        for (ClanType loser : result.losers()) {
            for (Fighter fighter : groups.get(loser)) {
                fighter.setArrivedFrom(fighter.getPosition());
                fighter.setPosition(retreatTile);
                context.events().publish(GameEvent.builder(GameEventType.FORCED_RETREAT)
                        .round(context.game().getRound())
                        .clan(loser)
                        .fighter(fighter.getId())
                        .from(position)
                        .to(retreatTile)
                        .message(fighter.getName() + " es arrastrado de vuelta a la casilla " + retreatTile + ".")
                        .build());
            }
        }
    }

    /**
     * Determina la casilla desde la que llego el vencedor. Si el luchador que
     * provoco el combate pertenece al clan vencedor, se usa su casilla de origen;
     * de lo contrario, la de un luchador del clan vencedor ya presente.
     */
    private int winnerArrivalTile(TileContext context, Map<ClanType, List<Fighter>> groups, ClanType winner) {
        if (context.movingFighter().getClan() == winner) {
            return context.movingFighter().getArrivedFrom();
        }
        return groups.get(winner).get(0).getArrivedFrom();
    }
}
