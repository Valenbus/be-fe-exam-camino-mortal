package com.caminomortal.game.domain.engine;

import com.caminomortal.common.exception.IllegalMoveException;
import com.caminomortal.game.domain.bot.DefaultBotStrategy;
import com.caminomortal.game.domain.combat.PathCombatResolver;
import com.caminomortal.game.domain.combat.WardenDuelResolver;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.GamePhase;
import com.caminomortal.game.domain.tile.DarkForestEffect;
import com.caminomortal.game.domain.tile.EndTileEffect;
import com.caminomortal.game.domain.tile.NetherFortressEffect;
import com.caminomortal.game.domain.tile.SafePlainsEffect;
import com.caminomortal.game.domain.tile.StartVillageEffect;
import com.caminomortal.game.domain.tile.SwampEffect;
import com.caminomortal.game.domain.tile.TileEffectRegistry;
import com.caminomortal.testutil.GameTestSupport;
import com.caminomortal.testutil.QueueDiceRoller;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameEngineTest {

    private GameEngine engine(QueueDiceRoller dice) {
        BoardFactory boardFactory = new BoardFactory();
        TileEffectRegistry registry = new TileEffectRegistry(List.of(
                new StartVillageEffect(), new SafePlainsEffect(), new DarkForestEffect(),
                new NetherFortressEffect(), new SwampEffect(), new EndTileEffect()));
        TurnProcessor turnProcessor = new TurnProcessor(
                dice, registry, new PathCombatResolver(), new WardenDuelResolver());
        return new GameEngine(
                new GameFactory(boardFactory),
                new TurnOrderService(),
                turnProcessor,
                new DefaultBotStrategy(),
                new WinConditionEvaluator(dice),
                dice);
    }

    @Test
    void createAndStartDeterminesOrderAndStopsAtHuman() {
        QueueDiceRoller dice = new QueueDiceRoller(6, 3, 2, 1);
        Game game = engine(dice).createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());

        assertThat(game.getPhase()).isEqualTo(GamePhase.IN_PROGRESS);
        assertThat(game.getTurnOrder()).containsExactly(
                ClanType.LIU_KANG, ClanType.RAIDEN, ClanType.SUB_ZERO, ClanType.SCORPION);
        assertThat(game.currentClanType()).isEqualTo(ClanType.LIU_KANG);
    }

    @Test
    void createAndStartPlaysLeadingBotsUntilHumanTurn() {
        // Orden: RAIDEN(6), SCORPION(3), SUB_ZERO(2), LIU_KANG(1) -> juegan 3 bots antes del humano.
        QueueDiceRoller dice = new QueueDiceRoller(1, 6, 2, 3, /* bots */ 1, 3, 6);
        Game game = engine(dice).createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());

        assertThat(game.currentClanType()).isEqualTo(ClanType.LIU_KANG);
        assertThat(game.fighterById("RAIDEN-1").orElseThrow().getPosition()).isEqualTo(1);
        assertThat(game.fighterById("SCORPION-1").orElseThrow().getPosition()).isEqualTo(3);
        assertThat(game.fighterById("SUB_ZERO-1").orElseThrow().getPosition()).isEqualTo(6);
    }

    @Test
    void processHumanTurnMovesFighterThenRunsBots() {
        QueueDiceRoller dice = new QueueDiceRoller(6, 3, 2, 1, /* humano */ 1, /* bots */ 1, 3, 6);
        GameEngine engine = engine(dice);
        Game game = engine.createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());

        engine.processHumanTurn(game, "LIU_KANG-1", DiceChoice.DEFAULT, new InMemoryGameEventLog());

        assertThat(game.fighterById("LIU_KANG-1").orElseThrow().getPosition()).isEqualTo(1);
        assertThat(game.currentClanType()).isEqualTo(ClanType.LIU_KANG);
        assertThat(game.getRound()).isEqualTo(2);
    }

    @Test
    void processHumanTurnRejectsWhenNotHumansTurn() {
        QueueDiceRoller dice = new QueueDiceRoller(6, 3, 2, 1);
        GameEngine engine = engine(dice);
        Game game = engine.createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());
        game.setCurrentTurnIndex(1); // RAIDEN

        assertThatThrownBy(() -> engine.processHumanTurn(
                game, "LIU_KANG-1", DiceChoice.DEFAULT, new InMemoryGameEventLog()))
                .isInstanceOf(IllegalMoveException.class);
    }

    @Test
    void processHumanTurnRejectsWhenGameFinished() {
        QueueDiceRoller dice = new QueueDiceRoller(6, 3, 2, 1);
        GameEngine engine = engine(dice);
        Game game = engine.createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());
        game.setPhase(GamePhase.FINISHED);

        assertThatThrownBy(() -> engine.processHumanTurn(
                game, "LIU_KANG-1", DiceChoice.DEFAULT, new InMemoryGameEventLog()))
                .isInstanceOf(IllegalMoveException.class);
    }

    @Test
    void processHumanTurnRejectsUnknownFighter() {
        QueueDiceRoller dice = new QueueDiceRoller(6, 3, 2, 1);
        GameEngine engine = engine(dice);
        Game game = engine.createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());

        assertThatThrownBy(() -> engine.processHumanTurn(
                game, "NO_EXISTE", DiceChoice.DEFAULT, new InMemoryGameEventLog()))
                .isInstanceOf(IllegalMoveException.class);
    }

    @Test
    void processHumanTurnRejectsFighterFromAnotherClan() {
        QueueDiceRoller dice = new QueueDiceRoller(6, 3, 2, 1);
        GameEngine engine = engine(dice);
        Game game = engine.createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());

        assertThatThrownBy(() -> engine.processHumanTurn(
                game, "RAIDEN-1", DiceChoice.DEFAULT, new InMemoryGameEventLog()))
                .isInstanceOf(IllegalMoveException.class);
    }

    @Test
    void processHumanTurnRejectsTrappedFighter() {
        QueueDiceRoller dice = new QueueDiceRoller(6, 3, 2, 1);
        GameEngine engine = engine(dice);
        Game game = engine.createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());
        game.fighterById("LIU_KANG-1").orElseThrow().trapInSwamp();

        assertThatThrownBy(() -> engine.processHumanTurn(
                game, "LIU_KANG-1", DiceChoice.DEFAULT, new InMemoryGameEventLog()))
                .isInstanceOf(IllegalMoveException.class);
    }

    @Test
    void humanCanWinByDefeatingTheWarden() {
        QueueDiceRoller dice = new QueueDiceRoller(
                6, 3, 2, 1, /* humano cae exacto en el End */ 2, /* duelo d8: 15 vs 6 */ 5, 5, 5, 2, 2, 2);
        GameEngine engine = engine(dice);
        Game game = engine.createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());
        GameTestSupport.place(game, "LIU_KANG-1", 28, 26);

        engine.processHumanTurn(game, "LIU_KANG-1", DiceChoice.DEFAULT, new InMemoryGameEventLog());

        assertThat(game.isFinished()).isTrue();
        assertThat(game.getWinner()).contains(ClanType.LIU_KANG);
    }
}
