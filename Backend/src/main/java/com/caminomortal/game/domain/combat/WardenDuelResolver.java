package com.caminomortal.game.domain.combat;

import com.caminomortal.game.domain.dice.BattleDie;
import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.GameConstants;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Resuelve el duelo final contra el Warden, el verdadero guardian del End: un
 * enfrentamiento individual (ningun aliado puede intervenir). El Warden solo conoce
 * un tipo de hueso, el dado d8, tanto para si mismo como para quien ose desafiarlo:
 * el luchador lanza tres dados d8 de pelea y el Warden responde con otros tres. Si
 * empatan, los dados vuelven a rodar hasta que el cielo decida un ganador.
 *
 * <p>Reutiliza el algoritmo de {@link AbstractDiceCombat} pero con un contrato propio
 * (luchador contra Warden), por lo que no implementa {@link CombatResolver}.</p>
 */
@Component
public class WardenDuelResolver extends AbstractDiceCombat {

    private static final String FIGHTER = "FIGHTER";
    private static final String WARDEN = "WARDEN";

    /**
     * Resuelve el duelo de un luchador contra el Warden.
     *
     * @param dice    dados a usar
     * @param events  sumidero de eventos
     * @param round   ronda actual
     * @param fighter luchador que enfrenta al Warden
     * @return resultado del duelo
     */
    public DuelResult resolve(DiceRoller dice, GameEventSink events, int round, Fighter fighter) {
        Map<String, Integer> diceCounts = new LinkedHashMap<>();
        diceCounts.put(FIGHTER, GameConstants.WARDEN_DUEL_DICE);
        diceCounts.put(WARDEN, GameConstants.WARDEN_DUEL_DICE);

        Competition competition = compete(dice, BattleDie.D8, diceCounts);
        boolean fighterWon = competition.winnerKey().equals(FIGHTER);
        int fighterTotal = competition.totals().get(FIGHTER);
        int wardenTotal = competition.totals().get(WARDEN);

        String message = String.format(
                "Duelo final: %s (%d) vs Warden (%d). %s",
                fighter.getName(), fighterTotal, wardenTotal,
                fighterWon ? "El guerrero triunfa!" : "El Warden se impone.");

        events.publish(GameEvent.builder(GameEventType.WARDEN_DUEL)
                .round(round)
                .clan(fighter.getClan())
                .fighter(fighter.getId())
                .message(message)
                .build());

        return new DuelResult(fighterWon, fighterTotal, wardenTotal);
    }
}
