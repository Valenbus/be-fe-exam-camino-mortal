package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;

/**
 * Capacidad de mover un luchador una cantidad de casillas y aplicar el efecto de
 * la casilla destino.
 *
 * <p>Se abstrae en una interfaz para que las casillas que provocan un movimiento
 * en cadena (el escape del pantano) puedan reutilizar la logica de movimiento del
 * motor sin acoplarse a su implementacion concreta.</p>
 */
@FunctionalInterface
public interface Mover {

    /**
     * Mueve al luchador {@code steps} casillas (con rebote en el End) y resuelve el
     * efecto del destino.
     *
     * @param game    partida en curso
     * @param fighter luchador a mover
     * @param steps   cantidad de casillas a avanzar
     * @param choice  dados elegidos por el clan que juega el turno
     * @param events  sumidero donde publicar los eventos generados
     */
    void moveAndResolve(Game game, Fighter fighter, int steps, DiceChoice choice, GameEventSink events);
}
