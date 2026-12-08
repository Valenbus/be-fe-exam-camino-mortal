package com.caminomortal.game.domain.bot;

import com.caminomortal.game.domain.dice.BattleDie;
import com.caminomortal.game.domain.dice.PathDie;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;

import java.util.Optional;

/**
 * Estrategia de decision de un bot: elige que luchador mover y que dados invocar en
 * su turno.
 *
 * <p>Los bots siguen exactamente las mismas reglas que el jugador humano; lo unico
 * que cambia es como eligen. Modelarlo como Strategy permite incorporar bots mas
 * astutos sin tocar el motor.</p>
 */
public interface BotStrategy {

    /**
     * Elige el luchador que el bot movera este turno.
     *
     * @param clan clan controlado por el bot
     * @param game partida en curso
     * @return el luchador elegido, o vacio si no hay ninguno elegible (debe saltear el turno)
     */
    Optional<Fighter> chooseFighter(Clan clan, Game game);

    /**
     * Elige que dado de camino invocara el bot para moverse.
     *
     * @param clan clan controlado por el bot
     * @param game partida en curso
     * @return el dado de camino elegido
     */
    PathDie choosePathDie(Clan clan, Game game);

    /**
     * Elige que dado de pelea usara el bot si desata un combate (en tanto atacante).
     *
     * @param clan clan controlado por el bot
     * @param game partida en curso
     * @return el dado de pelea elegido
     */
    BattleDie chooseBattleDie(Clan clan, Game game);
}
