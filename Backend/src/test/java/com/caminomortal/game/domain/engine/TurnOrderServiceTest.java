package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.testutil.QueueDiceRoller;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TurnOrderServiceTest {

    private final TurnOrderService service = new TurnOrderService();
    private final List<ClanType> clans = List.of(
            ClanType.LIU_KANG, ClanType.RAIDEN, ClanType.SUB_ZERO, ClanType.SCORPION);

    @Test
    void ordersByHighestRollDescending() {
        InMemoryGameEventLog log = new InMemoryGameEventLog();
        // LIU=4, RAIDEN=2, SUB=1, SCORPION=6 -> orden: SCORPION, LIU, RAIDEN, SUB
        List<ClanType> order = service.determineOrder(clans, new QueueDiceRoller(4, 2, 1, 6), log);

        assertThat(order).containsExactly(
                ClanType.SCORPION, ClanType.LIU_KANG, ClanType.RAIDEN, ClanType.SUB_ZERO);
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.TURN_ORDER);
    }

    @Test
    void breaksTieBetweenTwoClansWithReroll() {
        // Primera ronda: LIU=6, RAIDEN=6 (empate), SUB=2, SCORPION=1.
        // Desempate LIU=5, RAIDEN=3 -> LIU antes que RAIDEN.
        List<ClanType> order = service.determineOrder(
                clans, new QueueDiceRoller(6, 6, 2, 1, 5, 3), new InMemoryGameEventLog());

        assertThat(order).containsExactly(
                ClanType.LIU_KANG, ClanType.RAIDEN, ClanType.SUB_ZERO, ClanType.SCORPION);
    }

    @Test
    void rerollsWhenWholeGroupTies() {
        // Dos clanes empatan completamente (3-3) y luego se rompe (5-2).
        List<ClanType> order = service.determineOrder(
                List.of(ClanType.LIU_KANG, ClanType.RAIDEN),
                new QueueDiceRoller(3, 3, 5, 2), new InMemoryGameEventLog());

        assertThat(order).containsExactly(ClanType.LIU_KANG, ClanType.RAIDEN);
    }

    @Test
    void returnsSingleClanWithoutRolling() {
        // Un unico clan: no hace falta tirar el dado (caso base de la recursion).
        List<ClanType> order = service.determineOrder(
                List.of(ClanType.LIU_KANG), new QueueDiceRoller(), new InMemoryGameEventLog());

        assertThat(order).containsExactly(ClanType.LIU_KANG);
    }
}
