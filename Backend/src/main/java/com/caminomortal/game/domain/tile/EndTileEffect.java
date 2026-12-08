package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.combat.DuelResult;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.enums.GamePhase;
import com.caminomortal.game.domain.model.enums.TileType;
import org.springframework.stereotype.Component;

/**
 * El End: la isla flotante final donde aguarda el Warden, el verdadero guardian del
 * fin. Cuando un guerrero solitario cae exactamente en la ultima casilla, se desata
 * el duelo individual: ningun aliado puede intervenir.
 *
 * <ul>
 *   <li>Si el guerrero supera al Warden, su clan se consagra campeon y la partida termina.</li>
 *   <li>Si el Warden vence, el clan pierde una vida y el guerrero regresa a la aldea.</li>
 * </ul>
 */
@Component
public class EndTileEffect implements TileEffect {

    @Override
    public TileType type() {
        return TileType.END;
    }

    @Override
    public void apply(TileContext context) {
        Fighter fighter = context.movingFighter();
        Clan clan = context.game().clan(fighter.getClan());

        DuelResult duel = context.wardenDuel().resolve(
                context.dice(), context.events(), context.game().getRound(), fighter);

        if (duel.fighterWon()) {
            context.game().setWinner(fighter.getClan());
            context.game().setPhase(GamePhase.FINISHED);
            context.events().publish(GameEvent.builder(GameEventType.GAME_OVER)
                    .round(context.game().getRound())
                    .clan(fighter.getClan())
                    .fighter(fighter.getId())
                    .message(clan.getType().getDisplayName() + " derroto al Warden y se consagra campeon!")
                    .build());
            return;
        }

        clan.loseLives(1);
        context.events().publish(GameEvent.builder(GameEventType.LIFE_LOST)
                .round(context.game().getRound())
                .clan(fighter.getClan())
                .message(clan.getType().getDisplayName() + " pierde 1 vida ante el Warden. Vidas restantes: "
                        + clan.getLives() + ".")
                .build());

        fighter.respawn();
        context.events().publish(GameEvent.builder(GameEventType.RESPAWN)
                .round(context.game().getRound())
                .clan(fighter.getClan())
                .fighter(fighter.getId())
                .to(fighter.getPosition())
                .message(fighter.getName() + " regresa a la aldea de inicio.")
                .build());

        if (clan.isEliminated()) {
            context.events().publish(GameEvent.builder(GameEventType.CLAN_ELIMINATED)
                    .round(context.game().getRound())
                    .clan(fighter.getClan())
                    .message(clan.getType().getDisplayName() + " se quedo sin vidas.")
                    .build());
        }
    }
}
