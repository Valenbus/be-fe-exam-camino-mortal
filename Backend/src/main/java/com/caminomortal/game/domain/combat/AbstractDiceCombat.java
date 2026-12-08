package com.caminomortal.game.domain.combat;

import com.caminomortal.game.domain.dice.BattleDie;
import com.caminomortal.game.domain.dice.DiceRoller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Esqueleto comun de todos los combates por dados (patron Template Method).
 *
 * <p>Centraliza el algoritmo compartido: cada bando tira una cantidad de dados de
 * pelea del tipo elegido, se suman y gana la suma mas alta; si hay empate en el
 * maximo, todos vuelven a tirar hasta que alguien se imponga ("los dados volvian a
 * rodar hasta que alguien se alzara por encima del resto").</p>
 *
 * <p>Las subclases solo definen quienes participan, cuantos dados tira cada uno y
 * con que dado: {@code PathCombatResolver} (un dado por luchador presente, del tipo
 * que eligio el atacante) y {@code WardenDuelResolver} (tres dados d8 por bando).</p>
 */
public abstract class AbstractDiceCombat {

    /**
     * Tira {@code count} dados de pelea del tipo {@code die} y devuelve la suma.
     *
     * @param dice  dados a usar
     * @param die   tipo de dado de pelea a lanzar
     * @param count cantidad de dados a tirar
     * @return suma de las tiradas
     */
    protected int rollBattleDice(DiceRoller dice, BattleDie die, int count) {
        int sum = 0;
        for (int i = 0; i < count; i++) {
            sum += dice.roll(die);
        }
        return sum;
    }

    /**
     * Competencia generica de dados entre varios bandos, todos con el mismo tipo de
     * dado de pelea.
     *
     * @param dice       dados a usar
     * @param die        tipo de dado de pelea que lanzan todos los bandos
     * @param diceCounts cantidad de dados por bando (clave -&gt; cantidad), en orden estable
     * @return el bando ganador y los totales de la tirada decisiva
     */
    protected Competition compete(DiceRoller dice, BattleDie die, Map<String, Integer> diceCounts) {
        while (true) {
            Map<String, Integer> totals = new LinkedHashMap<>();
            int max = Integer.MIN_VALUE;
            for (Map.Entry<String, Integer> entry : diceCounts.entrySet()) {
                int total = rollBattleDice(dice, die, entry.getValue());
                totals.put(entry.getKey(), total);
                max = Math.max(max, total);
            }
            final int decisiveMax = max;
            List<String> leaders = totals.entrySet().stream()
                    .filter(e -> e.getValue() == decisiveMax)
                    .map(Map.Entry::getKey)
                    .toList();
            if (leaders.size() == 1) {
                return new Competition(leaders.get(0), totals);
            }
            // Empate en el maximo: vuelven a rodar todos los dados.
        }
    }

    /**
     * Resultado interno de una competencia de dados.
     *
     * @param winnerKey clave del bando ganador
     * @param totals    totales obtenidos por cada bando en la tirada decisiva
     */
    protected record Competition(String winnerKey, Map<String, Integer> totals) {
    }
}
