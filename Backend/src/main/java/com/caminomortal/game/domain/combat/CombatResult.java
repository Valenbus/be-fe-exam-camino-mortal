package com.caminomortal.game.domain.combat;

import com.caminomortal.game.domain.model.enums.ClanType;

import java.util.List;
import java.util.Map;

/**
 * Resultado de un combate de camino entre dos o mas clanes.
 *
 * @param winner clan vencedor (mayor suma de dados de pelea)
 * @param losers clanes derrotados
 * @param totals suma de dados obtenida por cada clan en la tirada decisiva
 */
public record CombatResult(ClanType winner, List<ClanType> losers, Map<ClanType, Integer> totals) {
}
