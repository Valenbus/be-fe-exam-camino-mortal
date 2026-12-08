package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.combat.CombatContext;
import com.caminomortal.game.domain.combat.CombatResult;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.TileType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Fortaleza del Nether: la temida zona de muerte subita. El castigo es mayor que en
 * el bosque: los perdedores no solo retroceden, sino que son devueltos enteros a la
 * aldea de inicio y su clan pierde tantas vidas como luchadores tuviera en esa casilla.
 */
@Component
public class NetherFortressEffect implements TileEffect {

    @Override
    public TileType type() {
        return TileType.NETHER_FORTRESS;
    }

    @Override
    public void apply(TileContext context) {
        int position = context.movingFighter().getPosition();
        Map<ClanType, List<Fighter>> groups = ClanGrouping.byClan(context.game().fightersAt(position));

        if (groups.size() < 2) {
            return;
        }

        CombatResult result = context.pathCombat().resolve(new CombatContext(
                groups, context.choice().battleDie(), context.dice(), context.events(), context.game().getRound()));

        for (ClanType loserType : result.losers()) {
            List<Fighter> losingFighters = groups.get(loserType);
            int lifeLoss = losingFighters.size();
            Clan loserClan = context.game().clan(loserType);
            loserClan.loseLives(lifeLoss);

            context.events().publish(GameEvent.builder(GameEventType.LIFE_LOST)
                    .round(context.game().getRound())
                    .clan(loserType)
                    .message(loserClan.getType().getDisplayName() + " pierde " + lifeLoss
                            + " vida(s) en el Nether. Vidas restantes: " + loserClan.getLives() + ".")
                    .build());

            for (Fighter fighter : losingFighters) {
                fighter.respawn();
                context.events().publish(GameEvent.builder(GameEventType.RESPAWN)
                        .round(context.game().getRound())
                        .clan(loserType)
                        .fighter(fighter.getId())
                        .to(fighter.getPosition())
                        .message(fighter.getName() + " es devuelto a la aldea de inicio.")
                        .build());
            }

            if (loserClan.isEliminated()) {
                context.events().publish(GameEvent.builder(GameEventType.CLAN_ELIMINATED)
                        .round(context.game().getRound())
                        .clan(loserType)
                        .message(loserClan.getType().getDisplayName() + " se quedo sin vidas.")
                        .build());
            }
        }
    }
}
