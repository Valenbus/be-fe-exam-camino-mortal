package com.caminomortal.testutil;

import com.caminomortal.game.domain.dice.Die;
import com.caminomortal.game.domain.dice.DiceRoller;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Doble de test de {@link DiceRoller} que devuelve tiradas predefinidas en orden.
 *
 * <p>Permite forzar de forma determinista cada rama de combate, movimiento y
 * desempate: el test sabe exactamente que "tirara" cada dado. Ignora la cantidad de
 * caras y el tipo de dado: entrega directamente el siguiente valor de la cola, que el
 * test interpreta como la cara que salio.</p>
 */
public class QueueDiceRoller implements DiceRoller {

    private final Deque<Integer> values = new ArrayDeque<>();

    /**
     * @param rolls secuencia de tiradas que devolvera, en orden
     */
    public QueueDiceRoller(int... rolls) {
        for (int roll : rolls) {
            values.add(roll);
        }
    }

    /** Agrega mas tiradas a la cola. */
    public QueueDiceRoller add(int... rolls) {
        for (int roll : rolls) {
            values.add(roll);
        }
        return this;
    }

    @Override
    public int roll(int sides) {
        if (values.isEmpty()) {
            throw new IllegalStateException("No quedan tiradas predefinidas en la cola");
        }
        return values.poll();
    }

    @Override
    public int roll(Die die) {
        // Devuelve el valor predefinido como la cara obtenida, sin importar el dado.
        return roll(die.faceCount());
    }
}
