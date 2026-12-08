package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.GamePhase;
import com.caminomortal.testutil.QueueDiceRoller;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WinConditionEvaluatorTest {

    private final GameFactory factory = new GameFactory(new BoardFactory());
    private final InMemoryGameEventLog log = new InMemoryGameEventLog();

    private Game game(int maxRounds) {
        return factory.createGame(ClanType.LIU_KANG, maxRounds);
    }

    @Test
    void gameContinuesWhileSeveralClansAliveAndUnderRoundCap() {
        Game game = game(200);
        new WinConditionEvaluator(new QueueDiceRoller()).evaluate(game, log);
        assertThat(game.isFinished()).isFalse();
    }

    @Test
    void lastClanStandingWins() {
        Game game = game(200);
        game.clan(ClanType.RAIDEN).loseLives(5);
        game.clan(ClanType.SUB_ZERO).loseLives(5);
        game.clan(ClanType.SCORPION).loseLives(5);

        new WinConditionEvaluator(new QueueDiceRoller()).evaluate(game, log);

        assertThat(game.isFinished()).isTrue();
        assertThat(game.getWinner()).contains(ClanType.LIU_KANG);
    }

    @Test
    void roundCapResolvedByMostLives() {
        Game game = game(1);
        game.incrementRound(); // ronda 2 > tope 1
        game.clan(ClanType.RAIDEN).loseLives(1);
        game.clan(ClanType.SUB_ZERO).loseLives(2);
        game.clan(ClanType.SCORPION).loseLives(3);

        new WinConditionEvaluator(new QueueDiceRoller()).evaluate(game, log);

        assertThat(game.isFinished()).isTrue();
        assertThat(game.getWinner()).contains(ClanType.LIU_KANG); // mas vidas
    }

    @Test
    void tieOnLivesResolvedByFurthestFighter() {
        Game game = game(1);
        game.incrementRound();
        game.clan(ClanType.SUB_ZERO).loseLives(5);
        game.clan(ClanType.SCORPION).loseLives(5);
        // LIU y RAIDEN siguen con 5 vidas; LIU tiene un luchador mas avanzado.
        game.fighterById("LIU_KANG-1").orElseThrow().setPosition(12);
        game.fighterById("RAIDEN-1").orElseThrow().setPosition(5);

        new WinConditionEvaluator(new QueueDiceRoller()).evaluate(game, log);

        assertThat(game.getWinner()).contains(ClanType.LIU_KANG);
    }

    @Test
    void tieOnLivesAndPositionResolvedByFinalRoll() {
        Game game = game(1);
        game.incrementRound();
        game.clan(ClanType.SUB_ZERO).loseLives(5);
        game.clan(ClanType.SCORPION).loseLives(5);
        // LIU y RAIDEN: mismas vidas y misma posicion (todos en la aldea).
        // Tirada final: empate 3-3, luego LIU 6 vs RAIDEN 1.
        new WinConditionEvaluator(new QueueDiceRoller(3, 3, 6, 1)).evaluate(game, log);

        assertThat(game.getWinner()).contains(ClanType.LIU_KANG);
    }

    @Test
    void allClansEliminatedStillProducesAChampion() {
        Game game = game(200);
        game.getClans().forEach(c -> c.loseLives(5));
        // Ningun clan con vidas: se decide entre todos por tirada final.
        new WinConditionEvaluator(new QueueDiceRoller(6, 1, 1, 1)).evaluate(game, log);

        assertThat(game.isFinished()).isTrue();
        assertThat(game.getWinner()).isPresent();
    }

    @Test
    void doesNothingIfGameAlreadyFinished() {
        Game game = game(200);
        game.setPhase(GamePhase.FINISHED);
        new WinConditionEvaluator(new QueueDiceRoller()).evaluate(game, log);
        assertThat(game.getWinner()).isEmpty();
    }
}
