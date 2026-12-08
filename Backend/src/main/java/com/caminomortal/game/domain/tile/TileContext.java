package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.combat.PathCombatResolver;
import com.caminomortal.game.domain.combat.WardenDuelResolver;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;

/**
 * Todo lo que un efecto de casilla necesita para actuar. Se pasa por parametro
 * (en vez de inyectar dependencias en cada efecto) para que los efectos sean
 * objetos sin estado, faciles de instanciar y testear directamente.
 *
 * @param game         partida en curso
 * @param movingFighter luchador que acaba de posar sus pies en la casilla
 * @param dice         dados a usar (compartidos con el combate)
 * @param events       sumidero de eventos para narrar lo ocurrido
 * @param pathCombat   resolutor de combates de camino
 * @param wardenDuel   resolutor del duelo contra el Warden
 * @param mover        capacidad de mover luchadores en cadena (escape del pantano)
 * @param choice       dados elegidos por el clan que juega el turno (camino y pelea)
 */
public record TileContext(
        Game game,
        Fighter movingFighter,
        DiceRoller dice,
        GameEventSink events,
        PathCombatResolver pathCombat,
        WardenDuelResolver wardenDuel,
        Mover mover,
        DiceChoice choice) {
}
