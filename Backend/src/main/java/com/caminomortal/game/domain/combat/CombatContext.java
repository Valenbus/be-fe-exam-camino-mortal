package com.caminomortal.game.domain.combat;

import com.caminomortal.game.domain.dice.BattleDie;
import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.enums.ClanType;

import java.util.List;
import java.util.Map;

/**
 * Datos necesarios para resolver un combate de camino.
 *
 * <p>El dado se pasa por contexto (no se inyecta en el resolutor) para que el
 * mismo {@link DiceRoller} se comparta entre movimiento y combate; asi los tests
 * controlan toda la secuencia de tiradas de forma determinista.</p>
 *
 * @param participants clanes presentes en la casilla y sus luchadores
 * @param battleDie    tipo de dado de pelea elegido por el equipo atacante; todos
 *                     los bandos lo lanzan sin excepcion
 * @param dice         dados a usar
 * @param events       sumidero de eventos para narrar el combate
 * @param round        ronda actual (para etiquetar los eventos)
 */
public record CombatContext(
        Map<ClanType, List<Fighter>> participants,
        BattleDie battleDie,
        DiceRoller dice,
        GameEventSink events,
        int round) {
}
