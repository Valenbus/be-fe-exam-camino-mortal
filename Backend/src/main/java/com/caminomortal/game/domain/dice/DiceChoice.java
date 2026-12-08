package com.caminomortal.game.domain.dice;

/**
 * La eleccion de dados que hace el clan que juega su turno: que dado de camino
 * invoca para moverse y que dado de pelea usara si desata un combate (en tanto
 * atacante). Se decide al inicio del turno y rige toda la cadena de eventos que
 * provoca ese movimiento.
 *
 * @param pathDie   dado de camino elegido para mover
 * @param battleDie dado de pelea elegido como atacante
 */
public record DiceChoice(PathDie pathDie, BattleDie battleDie) {

    /** Eleccion por defecto cuando el cliente no especifica dados (d6 de camino, d4 de pelea). */
    public static final DiceChoice DEFAULT = new DiceChoice(PathDie.D6, BattleDie.D4);

    /**
     * Crea una eleccion completando con los valores por defecto los dados omitidos.
     *
     * @param pathDie   dado de camino, o {@code null} para usar el de defecto
     * @param battleDie dado de pelea, o {@code null} para usar el de defecto
     * @return una eleccion con ambos dados resueltos
     */
    public static DiceChoice of(PathDie pathDie, BattleDie battleDie) {
        return new DiceChoice(
                pathDie != null ? pathDie : DEFAULT.pathDie(),
                battleDie != null ? battleDie : DEFAULT.battleDie());
    }
}
