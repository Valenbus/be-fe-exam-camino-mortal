package com.caminomortal.game.domain.bot;

import com.caminomortal.game.domain.dice.BattleDie;
import com.caminomortal.game.domain.dice.PathDie;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.testutil.GameTestSupport;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultBotStrategyTest {

    private final DefaultBotStrategy strategy = new DefaultBotStrategy();
    private final Game game = GameTestSupport.newGame(ClanType.LIU_KANG);

    private Fighter f(String id, int number, int position) {
        return new Fighter(id, ClanType.RAIDEN, number, position);
    }

    @Test
    void choosesMostAdvancedSelectableFighter() {
        Clan clan = new Clan(ClanType.RAIDEN,
                List.of(f("RAIDEN-1", 1, 0), f("RAIDEN-2", 2, 8), f("RAIDEN-3", 3, 3)), 5, true);

        Optional<Fighter> chosen = strategy.chooseFighter(clan, game);
        assertThat(chosen).isPresent();
        assertThat(chosen.get().getId()).isEqualTo("RAIDEN-2");
    }

    @Test
    void skipsTrappedFighters() {
        Fighter trapped = f("RAIDEN-2", 2, 10);
        trapped.trapInSwamp();
        Clan clan = new Clan(ClanType.RAIDEN, List.of(f("RAIDEN-1", 1, 4), trapped), 5, true);

        Optional<Fighter> chosen = strategy.chooseFighter(clan, game);
        assertThat(chosen).isPresent();
        assertThat(chosen.get().getId()).isEqualTo("RAIDEN-1");
    }

    @Test
    void returnsEmptyWhenAllFightersTrapped() {
        Fighter a = f("RAIDEN-1", 1, 4);
        Fighter b = f("RAIDEN-2", 2, 6);
        a.trapInSwamp();
        b.trapInSwamp();
        Clan clan = new Clan(ClanType.RAIDEN, List.of(a, b), 5, true);

        assertThat(strategy.chooseFighter(clan, game)).isEmpty();
    }

    @Test
    void invokesTheDeterministicD4Dice() {
        Clan clan = new Clan(ClanType.RAIDEN, List.of(f("RAIDEN-1", 1, 0)), 5, true);
        assertThat(strategy.choosePathDie(clan, game)).isEqualTo(PathDie.D4);
        assertThat(strategy.chooseBattleDie(clan, game)).isEqualTo(BattleDie.D4);
    }
}
