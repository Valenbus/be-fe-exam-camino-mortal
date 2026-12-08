package com.caminomortal.game.domain.dice;

import java.util.Locale;

/**
 * Los cuatro dados del camino que reemplazaron al viejo d6 para decidir el
 * movimiento. Cada uno tiene sus propios simbolos grabados:
 *
 * <pre>
 *   d3 -> 1 2 3
 *   d4 -> 1 1 2 4
 *   d6 -> 0 1 1 3 3 4
 *   d8 -> 0 0 1 1 2 2 3 4
 * </pre>
 *
 * <p>El clan que mueve elige cual invocar en su turno, por lo que cada dado ofrece
 * un perfil de riesgo distinto (algunos nunca sacan 0, otros pueden avanzar mas).</p>
 */
public enum PathDie implements Die {

    D3(1, 2, 3),
    D4(1, 1, 2, 4),
    D6(0, 1, 1, 3, 3, 4),
    D8(0, 0, 1, 1, 2, 2, 3, 4);

    private final int[] faces;

    PathDie(int... faces) {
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
