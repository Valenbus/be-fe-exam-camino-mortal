package com.caminomortal.game.domain.combat;

import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.enums.ClanType;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Resuelve los combates de camino: cada clan presente en la casilla aporta tantos
 * dados de pelea como luchadores tenga alli, suma los resultados y el total mas
 * alto se lleva la victoria. Si coinciden mas de dos clanes, todos tiran y solo la
 * suma mas alta vence; el resto, sin distincion, carga con la derrota.
 */
@Component
public class PathCombatResolver extends AbstractDiceCombat implements CombatResolver {

    @Override
    public CombatResult resolve(CombatContext context) {
        // Cada clan tira un dado por luchador presente en la casilla.
        Map<String, Integer> diceCounts = new LinkedHashMap<>();
        context.participants().forEach((clan, fighters) -> diceCounts.put(clan.name(), fighters.size()));

        Competition competition = compete(context.dice(), context.battleDie(), diceCounts);
        ClanType winner = ClanType.valueOf(competition.winnerKey());

        Map<ClanType, Integer> totals = competition.totals().entrySet().stream()
                .collect(Collectors.toMap(
                        e -> ClanType.valueOf(e.getKey()),
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new));

        List<ClanType> losers = context.participants().keySet().stream()
                .filter(clan -> clan != winner)
                .toList();

        context.events().publish(GameEvent.builder(GameEventType.COMBAT)
                .round(context.round())
                .clan(winner)
                .message(buildMessage(winner, totals))
                .build());

        return new CombatResult(winner, losers, totals);
    }

    private String buildMessage(ClanType winner, Map<ClanType, Integer> totals) {
        String detail = totals.entrySet().stream()
                .map(e -> e.getKey().getDisplayName() + "=" + e.getValue())
                .collect(Collectors.joining(", "));
        return "Combate (" + detail + "). Vence " + winner.getDisplayName() + ".";
    }
}
