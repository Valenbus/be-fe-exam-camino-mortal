package com.caminomortal.game.domain.event;

/**
 * Tipos de evento que ocurren durante una partida. El frontend los usa para
 * elegir iconos/estilos y narrar lo sucedido en cada ronda.
 */
public enum GameEventType {

    /** Se determino el orden de turnos (sorteo del destino). */
    TURN_ORDER,

    /** Comienza el turno de un clan. */
    TURN_STARTED,

    /** Un clan no tenia luchadores elegibles y salteo su turno. */
    TURN_SKIPPED,

    /** Resultado de una tirada de dado de camino (movimiento). */
    DICE_ROLL,

    /** Un luchador avanzo por el tablero. */
    MOVE,

    /** Se desato un combate y hubo un vencedor. */
    COMBAT,

    /** Los perdedores fueron arrastrados hacia atras (Bosque Oscuro). */
    FORCED_RETREAT,

    /** Un luchador quedo atrapado en el pantano. */
    SWAMP_TRAP,

    /** Un luchador escapo del pantano. */
    SWAMP_ESCAPE,

    /** Un clan perdio una o mas vidas. */
    LIFE_LOST,

    /** Un luchador renacio en la aldea de inicio. */
    RESPAWN,

    /** Duelo final contra el Warden, guardian del End. */
    WARDEN_DUEL,

    /** Un clan se quedo sin vidas y quedo eliminado. */
    CLAN_ELIMINATED,

    /** La partida termino: hay un campeon. */
    GAME_OVER
}
