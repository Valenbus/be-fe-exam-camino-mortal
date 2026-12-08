package com.caminomortal.game.domain.model.enums;

/**
 * Fases del ciclo de vida de una partida. Modela el patron State: cada fase
 * determina que acciones son validas en ese momento.
 */
public enum GamePhase {

    /** La partida se esta creando (clanes, luchadores y tablero). */
    SETUP,

    /** Sorteo del destino: se determina el orden de turnos tirando el dado de camino. */
    ROLL_ORDER,

    /** Partida en curso: los clanes juegan sus turnos. */
    IN_PROGRESS,

    /** Partida terminada: hay un campeon y no se aceptan mas turnos. */
    FINISHED
}
