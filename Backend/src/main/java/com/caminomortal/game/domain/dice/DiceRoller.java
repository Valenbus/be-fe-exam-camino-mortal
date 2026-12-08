package com.caminomortal.game.domain.dice;

/**
 * Abstraccion de los "huesos sagrados": las tiradas de dados.
 *
 * <p>Se modela como una interfaz inyectable para poder sustituir la aleatoriedad
 * real por tiradas predefinidas en los tests. Esto es lo que permite probar de
 * forma determinista cada rama de combate, movimiento y desempate, condicion
 * indispensable para alcanzar la cobertura exigida.</p>
 */
public interface DiceRoller {

    /**
     * Tira un dado uniforme de {@code sides} caras. Se usa para tiradas "neutras"
     * (el sorteo del destino y el desempate final), no para el camino ni la pelea,
     * que ahora usan dados de caras personalizadas.
     *
     * @param sides cantidad de caras del dado (debe ser positivo)
     * @return un valor entre 1 y {@code sides} inclusive
     */
    int roll(int sides);

    /**
     * Tira un dado de caras personalizadas (de camino o de pelea) y devuelve el
     * valor grabado en la cara obtenida. Cada cara tiene igual probabilidad.
     *
     * @param die dado a lanzar
     * @return el valor de la cara que salio
     */
    default int roll(Die die) {
        return die.faceAt(roll(die.faceCount()) - 1);
    }
}
