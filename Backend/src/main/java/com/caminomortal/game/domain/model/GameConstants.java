package com.caminomortal.game.domain.model;

/**
 * Constantes centrales de las reglas del Camino Mortal.
 *
 * <p>Centralizar estos valores facilita crear variantes del juego (por ejemplo
 * un tablero mas largo o clanes con mas vidas) modificando un unico lugar.</p>
 */
public final class GameConstants {

    private GameConstants() {
        // Clase de utilidad: no instanciable.
    }

    /**
     * Caras del dado neutro y uniforme que se usa para tiradas que no son de camino
     * ni de pelea: el sorteo del destino (orden de turnos) y el desempate final.
     */
    public static final int DESTINY_DIE_SIDES = 6;

    /** Cantidad de luchadores por clan. */
    public static final int FIGHTERS_PER_CLAN = 4;

    /** Vidas iniciales compartidas por cada clan. */
    public static final int INITIAL_LIVES = 5;

    /** Indice de la aldea de inicio (casilla 0), donde nacen y renacen los luchadores. */
    public static final int START_TILE = 0;

    /**
     * Indice de la casilla final (El End), donde aguarda el Warden. Funciona como un
     * espejo: un movimiento que la supera rebota y retrocede, y el duelo solo se
     * desata cuando un luchador termina su movimiento exactamente en esta casilla.
     */
    public static final int END_TILE = 30;

    /** Cantidad de dados de pelea (d8) que lanzan el luchador y el Warden en el duelo final. */
    public static final int WARDEN_DUEL_DICE = 3;
}
