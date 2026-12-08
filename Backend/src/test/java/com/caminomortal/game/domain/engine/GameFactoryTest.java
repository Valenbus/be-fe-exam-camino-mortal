package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.GameConstants;
import com.caminomortal.game.domain.model.enums.ClanType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameFactoryTest {

    private final GameFactory factory = new GameFactory(new BoardFactory());

    @Test
    void createsFourClansWithHumanAndBots() {
        Game game = factory.createGame(ClanType.SUB_ZERO, 200);

        assertThat(game.getClans()).hasSize(4);
        assertThat(game.humanClan().getType()).isEqualTo(ClanType.SUB_ZERO);
        assertThat(game.clan(ClanType.SUB_ZERO).isBot()).isFalse();
        assertThat(game.clan(ClanType.LIU_KANG).isBot()).isTrue();
        assertThat(game.clan(ClanType.RAIDEN).isBot()).isTrue();
        assertThat(game.clan(ClanType.SCORPION).isBot()).isTrue();
    }

    @Test
    void eachClanHasFourFightersAtStartWithFullLives() {
        Game game = factory.createGame(ClanType.LIU_KANG, 200);

        for (Clan clan : game.getClans()) {
            assertThat(clan.getFighters()).hasSize(GameConstants.FIGHTERS_PER_CLAN);
            assertThat(clan.getLives()).isEqualTo(GameConstants.INITIAL_LIVES);
            assertThat(clan.getFighters())
                    .allSatisfy(f -> assertThat(f.getPosition()).isEqualTo(GameConstants.START_TILE));
        }
        assertThat(game.fighterById("LIU_KANG-1")).isPresent();
        assertThat(game.fighterById("SCORPION-4")).isPresent();
    }
}
