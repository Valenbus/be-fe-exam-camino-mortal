package com.caminomortal.game.domain.combat;

import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.testutil.QueueDiceRoller;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WardenDuelResolverTest {

    private final WardenDuelResolver resolver = new WardenDuelResolver();
    private final Fighter fighter = new Fighter("LIU_KANG-1", ClanType.LIU_KANG, 1, 30);

    @Test
    void fighterBeatsWarden() {
        InMemoryGameEventLog log = new InMemoryGameEventLog();
        // Luchador: 5+5+5=15. Warden: 2+2+2=6 (caras posibles del d8 de pelea).
        DuelResult result = resolver.resolve(new QueueDiceRoller(5, 5, 5, 2, 2, 2), log, 1, fighter);

        assertThat(result.fighterWon()).isTrue();
        assertThat(result.fighterTotal()).isEqualTo(15);
        assertThat(result.wardenTotal()).isEqualTo(6);
        assertThat(log.getEvents()).hasSize(1);
    }

    @Test
    void wardenBeatsFighter() {
        // Luchador: 2+2+2=6. Warden: 5+5+5=15.
        DuelResult result = resolver.resolve(
                new QueueDiceRoller(2, 2, 2, 5, 5, 5), new InMemoryGameEventLog(), 1, fighter);

        assertThat(result.fighterWon()).isFalse();
    }

    @Test
    void tieForcesReroll() {
        // Empate 9-9, luego el luchador gana 15-6.
        DuelResult result = resolver.resolve(
                new QueueDiceRoller(3, 3, 3, 3, 3, 3, 5, 5, 5, 2, 2, 2),
                new InMemoryGameEventLog(), 1, fighter);

        assertThat(result.fighterWon()).isTrue();
    }
}
