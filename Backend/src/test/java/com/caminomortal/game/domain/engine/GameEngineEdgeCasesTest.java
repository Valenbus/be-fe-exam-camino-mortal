package com.caminomortal.game.domain.engine;

import com.caminomortal.common.exception.IllegalMoveException;
import com.caminomortal.game.domain.bot.BotStrategy;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.GamePhase;
import com.caminomortal.testutil.GameTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

/**
 * Cubre las ramas de flujo del {@link GameEngine} que no se alcanzan con una
 * partida "normal": fase invalida, bot sin luchadores, fin de partida en medio
 * de los turnos automaticos y avance cuando ya no queda ningun clan con vidas.
 *
 * <p>Usa colaboradores simulados (Mockito) para forzar de forma determinista
 * cada situacion de borde sin depender de tiradas de dados encadenadas.</p>
 */
@ExtendWith(MockitoExtension.class)
class GameEngineEdgeCasesTest {

    private static final List<ClanType> ORDER = List.of(
            ClanType.LIU_KANG, ClanType.RAIDEN, ClanType.SUB_ZERO, ClanType.SCORPION);

    @Mock
    private GameFactory gameFactory;
    @Mock
    private TurnOrderService turnOrderService;
    @Mock
    private TurnProcessor turnProcessor;
    @Mock
    private BotStrategy botStrategy;
    @Mock
    private WinConditionEvaluator winEvaluator;
    @Mock
    private DiceRoller dice;

    private GameEngine engine() {
        return new GameEngine(gameFactory, turnOrderService, turnProcessor,
                botStrategy, winEvaluator, dice);
    }

    private static Game inProgressGame() {
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG);
        game.setTurnOrder(ORDER);
        game.setCurrentTurnIndex(0);
        game.setPhase(GamePhase.IN_PROGRESS);
        return game;
    }

    @Test
    void processHumanTurnRejectsWhenGameNotInProgress() {
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG); // fase SETUP, no terminada

        assertThatThrownBy(() ->
                engine().processHumanTurn(game, "LIU_KANG-1", DiceChoice.DEFAULT, new InMemoryGameEventLog()))
                .isInstanceOf(IllegalMoveException.class)
                .hasMessageContaining("no esta en curso");
    }

    @Test
    void botSkipsTurnWhenItHasNoSelectableFighters() {
        Game game = inProgressGame();
        when(botStrategy.chooseFighter(any(), any())).thenReturn(Optional.empty());
        InMemoryGameEventLog events = new InMemoryGameEventLog();

        engine().processHumanTurn(game, "LIU_KANG-1", DiceChoice.DEFAULT, events);

        assertThat(game.isFinished()).isFalse();
        assertThat(events.getEvents())
                .anyMatch(e -> e.type() == GameEventType.TURN_SKIPPED);
    }

    @Test
    void stopsAutoPlayWhenWinEvaluatorEndsTheGame() {
        Game game = inProgressGame();
        doAnswer(invocation -> {
            game.setPhase(GamePhase.FINISHED);
            return null;
        }).when(winEvaluator).evaluate(any(), any());

        engine().processHumanTurn(game, "LIU_KANG-1", DiceChoice.DEFAULT, new InMemoryGameEventLog());

        assertThat(game.isFinished()).isTrue();
    }

    @Test
    void stopsAutoPlayWhenABotTurnEndsTheGame() {
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG);
        when(gameFactory.createGame(ClanType.LIU_KANG, 200)).thenReturn(game);
        when(turnOrderService.determineOrder(any(), any(), any())).thenReturn(List.of(
                ClanType.RAIDEN, ClanType.LIU_KANG, ClanType.SUB_ZERO, ClanType.SCORPION));
        Fighter raiden = game.fighterById("RAIDEN-1").orElseThrow();
        when(botStrategy.chooseFighter(any(), any())).thenReturn(Optional.of(raiden));
        doAnswer(invocation -> {
            game.setPhase(GamePhase.FINISHED);
            return null;
        }).when(turnProcessor).executeTurn(any(), any(), any(), any());

        Game result = engine().createAndStart(ClanType.LIU_KANG, 200, new InMemoryGameEventLog());

        assertThat(result.isFinished()).isTrue();
    }

    @Test
    void humanSkipsTurnWhenAllItsFightersAreTrapped() {
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG);
        // Atrapa a los cuatro luchadores del humano: no le queda ninguno elegible.
        game.clan(ClanType.LIU_KANG).getFighters().forEach(Fighter::trapInSwamp);

        when(gameFactory.createGame(ClanType.LIU_KANG, 200)).thenReturn(game);
        when(turnOrderService.determineOrder(any(), any(), any())).thenReturn(ORDER);

        // Deja correr un ciclo (donde el humano saltea) y luego cierra la partida
        // para no quedar en un bucle infinito con el evaluador simulado.
        int[] calls = {0};
        doAnswer(invocation -> {
            if (++calls[0] >= 2) {
                game.setPhase(GamePhase.FINISHED);
            }
            return null;
        }).when(winEvaluator).evaluate(any(), any());

        InMemoryGameEventLog events = new InMemoryGameEventLog();
        engine().createAndStart(ClanType.LIU_KANG, 200, events);

        assertThat(events.getEvents())
                .anyMatch(e -> e.type() == GameEventType.TURN_SKIPPED
                        && e.clan() == ClanType.LIU_KANG);
    }

    @Test
    void advanceFallsThroughWhenEveryClanIsEliminated() {
        Game game = inProgressGame();
        game.getClans().forEach(clan -> clan.loseLives(clan.getLives())); // todos sin vidas
        doAnswer(invocation -> {
            game.setPhase(GamePhase.FINISHED);
            return null;
        }).when(winEvaluator).evaluate(any(), any());

        engine().processHumanTurn(game, "LIU_KANG-1", DiceChoice.DEFAULT, new InMemoryGameEventLog());

        assertThat(game.isFinished()).isTrue();
    }
}
