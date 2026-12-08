package com.caminomortal.game.domain.dice;

import java.util.Locale;

/**
 * Los dados de pelea que reemplazaron al viejo d4 para resolver los combates. Cada
 * uno tiene sus propios simbolos grabados:
 *
 * <pre>
 *   d4 -> 1 3 3 5
 *   d6 -> 0 1 2 3 5 5
 *   d8 -> 0 0 2 2 3 4 4 5
 * </pre>
 *
 * <p>Cuando estalla un combate, el equipo atacante elige que tipo de dado de pelea
 * se usara y, una vez elegido, todos los participantes lo lanzan sin excepcion. El
 * Warden, en cambio, solo conoce el {@link #D8} tanto para si como para su retador.</p>
 */
public enum BattleDie implements Die {

    D4(1, 3, 3, 5),
    D6(0, 1, 2, 3, 5, 5),
    D8(0, 0, 2, 2, 3, 4, 4, 5);

    private final int[] faces;

    BattleDie(int... faces) {
        this.faces = faces;
    }

    @Override
    public int faceCount() {
        return faces.length;
    }

    @Override
    public int faceAt(int index) {
        return faces[index];
    }

    @Override
    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }
}
