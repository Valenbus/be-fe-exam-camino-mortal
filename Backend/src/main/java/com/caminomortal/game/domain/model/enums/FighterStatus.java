package com.caminomortal.game.domain.model.enums;

/**
 * Estado de un luchador dentro de la partida.
 *
 * <p>Un luchador nunca desaparece de forma permanente: si cae, renace en la aldea
 * de inicio y vuelve a estar {@link #ACTIVE}. El unico estado que impide al lider
 * elegirlo es {@link #TRAPPED_IN_SWAMP}.</p>
 */
public enum FighterStatus {

    /** Disponible: puede ser elegido por el lider para moverse. */
    ACTIVE,

    /** Atrapado en el pantano de slime: bloqueado, no puede ser elegido hasta liberarse. */
    TRAPPED_IN_SWAMP
}
