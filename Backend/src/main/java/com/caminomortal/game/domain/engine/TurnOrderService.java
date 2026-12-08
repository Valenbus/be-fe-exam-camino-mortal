package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.GameConstants;
import com.caminomortal.game.domain.model.enums.ClanType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * El "sorteo del destino": determina el orden de turnos antes de que nadie de un paso.
 *
 * <p>Cada clan lanza el dado de camino; el resultado mas alto abre el turno,
 * ordenando a los demas de mayor a menor. Si dos o mas clanes empatan, esos clanes
 * vuelven a tirar entre si una y otra vez hasta que el empate se rompa.</p>
 */
@Component
public class TurnOrderService {

    /**
     * Calcula el orden de turnos de una lista de clanes.
     *
     * @param clanTypes clanes participantes
     * @param dice      dados a usar
     * @param events    sumidero de eventos
     * @return orden de turnos (de quien juega primero a quien juega ultimo)
     */
    public List<ClanType> determineOrder(List<ClanType> clanTypes, DiceRoller dice, GameEventSink events) {
        List<ClanType> order = orderGroup(clanTypes, dice);

        String detail = order.stream().map(ClanType::getDisplayName).collect(Collectors.joining(" > "));
        events.publish(GameEvent.builder(GameEventType.TURN_ORDER)
                .round(1)
                .message("Sorteo del destino. Orden de turnos: " + detail + ".")
                .build());

        return order;
    }

    /**
     * Ordena recursivamente un grupo de clanes por su tirada, resolviendo empates
     * con nuevas tiradas entre los clanes empatados.
     */
    private List<ClanType> orderGroup(List<ClanType> group, DiceRoller dice) {
        if (group.size() == 1) {
            return new ArrayList<>(group);
        }

        Map<ClanType, Integer> rolls = new LinkedHashMap<>();
        for (ClanType clan : group) {
            rolls.put(clan, dice.roll(GameConstants.DESTINY_DIE_SIDES));
        }

        List<Integer> distinctValuesDesc = rolls.values().stream()
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        // Empate total entre todo el grupo: vuelven a tirar entre si.
        if (distinctValuesDesc.size() == 1) {
            return orderGroup(group, dice);
        }

        List<ClanType> ordered = new ArrayList<>();
        for (int value : distinctValuesDesc) {
            List<ClanType> tied = group.stream()
                    .filter(clan -> rolls.get(clan) == value)
                    .toList();
            if (tied.size() == 1) {
                ordered.add(tied.get(0));
            } else {
                ordered.addAll(orderGroup(tied, dice));
            }
        }
        return ordered;
    }
}
