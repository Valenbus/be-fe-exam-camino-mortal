package com.caminomortal.game.domain.combat;

/**
 * Estrategia de resolucion de combates de camino.
 *
 * <p>Permite intercambiar o agregar formas de combate sin tocar las casillas que
 * lo invocan (patron Strategy).</p>
 */
public interface CombatResolver {

    /**
     * Resuelve un combate entre los clanes presentes en una casilla.
     *
     * @param context participantes, dados y sumidero de eventos
     * @return resultado con vencedor, perdedores y totales
     */
    CombatResult resolve(CombatContext context);
}
