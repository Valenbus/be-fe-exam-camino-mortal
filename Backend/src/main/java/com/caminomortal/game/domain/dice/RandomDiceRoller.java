package com.caminomortal.game.domain.dice;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Implementacion de produccion de {@link DiceRoller}: tiradas realmente aleatorias.
 *
 * <p>Usa {@link ThreadLocalRandom} para ser segura ante concurrencia (varias
 * partidas en paralelo) sin contension.</p>
 */
@Component
public class RandomDiceRoller implements DiceRoller {

    @Override
    public int roll(int sides) {
        if (sides < 1) {
            throw new IllegalArgumentException("Un dado debe tener al menos una cara: " + sides);
        }
        return ThreadLocalRandom.current().nextInt(1, sides + 1);
    }
}
