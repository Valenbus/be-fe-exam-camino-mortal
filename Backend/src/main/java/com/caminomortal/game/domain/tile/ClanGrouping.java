package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.enums.ClanType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utilidad para agrupar luchadores por clan, manteniendo el orden de aparicion.
 * La usan los efectos de casilla que necesitan determinar que clanes coinciden en
 * una casilla para resolver un combate.
 */
final class ClanGrouping {

    private ClanGrouping() {
    }

    /**
     * Agrupa una lista de luchadores por su clan.
     *
     * @param fighters luchadores a agrupar
     * @return mapa clan -> luchadores de ese clan, en orden estable
     */
    static Map<ClanType, List<Fighter>> byClan(List<Fighter> fighters) {
        return fighters.stream().collect(Collectors.groupingBy(
                Fighter::getClan, LinkedHashMap::new, Collectors.toList()));
    }
}
