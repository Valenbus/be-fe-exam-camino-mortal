package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.model.enums.TileType;

/**
 * Estrategia que encapsula la "ley" de un tipo de casilla (patron Strategy).
 *
 * <p>Es el corazon de la extensibilidad del juego: cada terreno implementa su
 * propio efecto, y agregar una nueva regla consiste en crear una nueva clase que
 * implemente esta interfaz, sin modificar las casillas ya existentes ni el motor
 * (principio Open/Closed). El registro automatico se hace en
 * {@link TileEffectRegistry}.</p>
 */
public interface TileEffect {

    /** @return el tipo de casilla que maneja esta estrategia. */
    TileType type();

    /**
     * Aplica el efecto de la casilla sobre el luchador que acaba de llegar.
     *
     * @param context datos de la partida, dados, eventos y resolutores de combate
     */
    void apply(TileContext context);
}
