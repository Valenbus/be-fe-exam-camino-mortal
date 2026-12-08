package com.caminomortal.game.domain.combat;

import com.caminomortal.game.domain.dice.BattleDie;
import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.testutil.QueueDiceRoller;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PathCombatResolverTest {

    private final PathCombatResolver resolver = new PathCombatResolver();

    private Fighter fighter(String id, ClanType clan, int number) {
        return new Fighter(id, clan, number, 5);
    }

    @Test
    void twoClansHighestSumWins() {
        Map<ClanType, List<Fighter>> participants = new LinkedHashMap<>();
        participants.put(ClanType.LIU_KANG, List.of(fighter("LIU_KANG-1", ClanType.LIU_KANG, 1)));
        participants.put(ClanType.RAIDEN, List.of(fighter("RAIDEN-1", ClanType.RAIDEN, 1)));

        InMemoryGameEventLog log = new InMemoryGameEventLog();
        // LIU_KANG tira 3, RAIDEN tira 1.
        CombatResult result = resolver.resolve(
                new CombatContext(participants, BattleDie.D4, new QueueDiceRoller(3, 1), log, 1));

        assertThat(result.winner()).isEqualTo(ClanType.LIU_KANG);
        assertThat(result.losers()).containsExactly(ClanType.RAIDEN);
        assertThat(result.totals()).containsEntry(ClanType.LIU_KANG, 3).containsEntry(ClanType.RAIDEN, 1);
        assertThat(log.getEvents()).hasSize(1);
    }

    @Test
    void tieForcesReroll() {
        Map<ClanType, List<Fighter>> participants = new LinkedHashMap<>();
        participants.put(ClanType.LIU_KANG, List.of(fighter("LIU_KANG-1", ClanType.LIU_KANG, 1)));
        participants.put(ClanType.RAIDEN, List.of(fighter("RAIDEN-1", ClanType.RAIDEN, 1)));

        // Primera ronda 2-2 (empate), segunda ronda 4-1.
        CombatResult result = resolver.resolve(new CombatContext(
                participants, BattleDie.D4, new QueueDiceRoller(2, 2, 4, 1), new InMemoryGameEventLog(), 1));

        assertThat(result.winner()).isEqualTo(ClanType.LIU_KANG);
    }

    @Test
    void moreThanTwoClansOnlyHighestWins() {
        Map<ClanType, List<Fighter>> participants = new LinkedHashMap<>();
        participants.put(ClanType.LIU_KANG, List.of(fighter("LIU_KANG-1", ClanType.LIU_KANG, 1)));
        participants.put(ClanType.RAIDEN, List.of(fighter("RAIDEN-1", ClanType.RAIDEN, 1)));
        participants.put(ClanType.SUB_ZERO, List.of(fighter("SUB_ZERO-1", ClanType.SUB_ZERO, 1)));

        CombatResult result = resolver.resolve(new CombatContext(
                participants, BattleDie.D4, new QueueDiceRoller(4, 2, 1), new InMemoryGameEventLog(), 1));

        assertThat(result.winner()).isEqualTo(ClanType.LIU_KANG);
        assertThat(result.losers()).containsExactlyInAnyOrder(ClanType.RAIDEN, ClanType.SUB_ZERO);
    }

    @Test
    void clanRollsOneDiePerFighter() {
        Map<ClanType, List<Fighter>> participants = new LinkedHashMap<>();
        participants.put(ClanType.LIU_KANG, List.of(
                fighter("LIU_KANG-1", ClanType.LIU_KANG, 1),
                fighter("LIU_KANG-2", ClanType.LIU_KANG, 2)));
        participants.put(ClanType.RAIDEN, List.of(fighter("RAIDEN-1", ClanType.RAIDEN, 1)));

        // LIU_KANG tira dos dados (3 + 3 = 6), RAIDEN uno (4).
        CombatResult result = resolver.resolve(new CombatContext(
                participants, BattleDie.D4, new QueueDiceRoller(3, 3, 4), new InMemoryGameEventLog(), 1));

        assertThat(result.winner()).isEqualTo(ClanType.LIU_KANG);
        assertThat(result.totals()).containsEntry(ClanType.LIU_KANG, 6);
    }
}
