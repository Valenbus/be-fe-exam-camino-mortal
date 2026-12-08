package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.GameConstants;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.GamePhase;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Evalua las condiciones de fin de partida que no implican vencer al Warden.
 *
 * <p>La gloria solo tiene un camino verdadero: derrotar al Warden (eso lo decide el
 * efecto del End). Pero si la guerra se extiende, la partida tambien termina cuando
 * solo queda un clan con vidas o se alcanza el tope de rondas configurado. En ese
 * caso vence quien conserve mas vidas; si empatan, quien tenga el luchador mas
 * avanzado; y si aun asi persiste el empate, una tirada final decide sin apelacion.</p>
 */
@Component
public class WinConditionEvaluator {

    private final DiceRoller dice;

    public WinConditionEvaluator(DiceRoller dice) {
        this.dice = dice;
    }

    /**
     * Comprueba si la partida debe terminar (por eliminacion o tope de rondas) y, en
     * tal caso, fija el campeon y marca la partida como finalizada.
     *
     * @param game   partida en curso
     * @param events sumidero de eventos
     */
    public void evaluate(Game game, GameEventSink events) {
        if (game.isFinished()) {
            return; // El Warden ya decidio un campeon.
        }

        List<Clan> alive = game.aliveClans();
        boolean reachedRoundCap = game.getRound() > game.getMaxRounds();

        if (alive.size() > 1 && !reachedRoundCap) {
            return; // La guerra continua.
        }

        ClanType champion = decideByTiebreak(game);
        game.setWinner(champion);
        game.setPhase(GamePhase.FINISHED);

        String reason = reachedRoundCap
                ? "Se alcanzo el tope de rondas"
                : "Solo queda un clan en pie";
        events.publish(GameEvent.builder(GameEventType.GAME_OVER)
                .round(game.getRound())
                .clan(champion)
                .message(reason + ". Campeon por descarte: " + champion.getDisplayName() + ".")
                .build());
    }

    /**
     * Aplica el orden de desempate: mas vidas, luego luchador mas avanzado, luego
     * una tirada final.
     */
    private ClanType decideByTiebreak(Game game) {
        List<Clan> candidates = game.aliveClans();
        if (candidates.isEmpty()) {
            candidates = game.getClans();
        }

        int maxLives = candidates.stream().mapToInt(Clan::getLives).max().orElse(0);
        List<Clan> byLives = candidates.stream().filter(c -> c.getLives() == maxLives).toList();
        if (byLives.size() == 1) {
            return byLives.get(0).getType();
        }

        int maxPosition = byLives.stream().mapToInt(Clan::furthestPosition).max().orElse(0);
        List<Clan> byPosition = byLives.stream().filter(c -> c.furthestPosition() == maxPosition).toList();
        if (byPosition.size() == 1) {
            return byPosition.get(0).getType();
        }

        return rollOff(byPosition);
    }

    /**
     * Tirada final entre clanes empatados: cada uno tira el dado de camino; gana el
     * mas alto y, si vuelven a empatar, se repite entre los empatados.
     */
    private ClanType rollOff(List<Clan> tied) {
        List<Clan> contenders = new ArrayList<>(tied);
        while (contenders.size() > 1) {
            int max = Integer.MIN_VALUE;
            List<Clan> winners = new ArrayList<>();
            List<Integer> rolls = new ArrayList<>();
            for (Clan clan : contenders) {
                rolls.add(dice.roll(GameConstants.DESTINY_DIE_SIDES));
            }
            for (int roll : rolls) {
                max = Math.max(max, roll);
            }
            for (int i = 0; i < contenders.size(); i++) {
                if (rolls.get(i) == max) {
                    winners.add(contenders.get(i));
                }
            }
            contenders = winners;
        }
        return contenders.get(0).getType();
    }
}
