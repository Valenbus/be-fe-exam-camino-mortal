package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.combat.PathCombatResolver;
import com.caminomortal.game.domain.combat.WardenDuelResolver;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.GameConstants;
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

class TurnProcessorTest {

    private TileEffectRegistry registry() {
        return new TileEffectRegistry(List.of(
                new StartVillageEffect(), new SafePlainsEffect(), new DarkForestEffect(),
                new NetherFortressEffect(), new SwampEffect(), new EndTileEffect()));
    }

    private TurnProcessor processor(QueueDiceRoller dice) {
        return new TurnProcessor(dice, registry(), new PathCombatResolver(), new WardenDuelResolver());
    }

    @Test
    void executeTurnRollsChosenPathDieAndMoves() {
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG);
        Fighter fighter = game.fighterById("LIU_KANG-1").orElseThrow();
        InMemoryGameEventLog log = new InMemoryGameEventLog();

        // El dado de camino "saca" 1 -> avanza a la casilla 1 (llanura segura, sin efecto).
        processor(new QueueDiceRoller(1)).executeTurn(game, fighter, DiceChoice.DEFAULT, log);

        assertThat(fighter.getPosition()).isEqualTo(1);
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.MOVE);
    }

    @Test
    void exactLandingOnEndTriggersWardenDuelAndCanWin() {
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG);
        Fighter fighter = GameTestSupport.place(game, "LIU_KANG-1", 28, 26);
        InMemoryGameEventLog log = new InMemoryGameEventLog();

        // Avanza 2 desde la casilla 28 -> cae exacto en el End (30) y vence al Warden (15 vs 6).
        processor(new QueueDiceRoller(5, 5, 5, 2, 2, 2))
                .moveAndResolve(game, fighter, 2, DiceChoice.DEFAULT, log);

        assertThat(fighter.getPosition()).isEqualTo(GameConstants.END_TILE);
        assertThat(game.getPhase()).isEqualTo(GamePhase.FINISHED);
        assertThat(game.getWinner()).contains(ClanType.LIU_KANG);
    }

    @Test
    void overshootingEndBouncesBackInsteadOfDueling() {
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG);
        Fighter fighter = GameTestSupport.place(game, "LIU_KANG-1", 28, 26);
        InMemoryGameEventLog log = new InMemoryGameEventLog();

        // Avanza 5 desde 28 -> 33 rebota a 27 (28->...->30->29->28->27). No hay duelo.
        processor(new QueueDiceRoller()).moveAndResolve(game, fighter, 5, DiceChoice.DEFAULT, log);

        assertThat(fighter.getPosition()).isEqualTo(27);
        assertThat(game.isFinished()).isFalse();
        GameEvent move = log.getEvents().stream()
                .filter(e -> e.type() == GameEventType.MOVE).findFirst().orElseThrow();
        assertThat(move.message()).contains("rebota");
        assertThat(log.getEvents()).noneMatch(e -> e.type() == GameEventType.WARDEN_DUEL);
    }

    @Test
    void zeroStepRollKeepsFighterInPlaceWithoutInvalidState() {
        // Los nuevos dados de camino tienen caras con valor 0 (d6: 0 1 1 3 3 4): una
        // tirada de 0 deja al luchador donde estaba, sin avanzar ni romper nada.
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG);
        Fighter fighter = GameTestSupport.place(game, "LIU_KANG-1", 1, 1); // llanura segura
        InMemoryGameEventLog log = new InMemoryGameEventLog();

        processor(new QueueDiceRoller(0)).executeTurn(game, fighter, DiceChoice.DEFAULT, log);

        assertThat(fighter.getPosition()).isEqualTo(1);
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.MOVE);
        assertThat(log.getEvents()).noneMatch(e -> e.type() == GameEventType.COMBAT);
    }

    @Test
    void zeroStepRollOnCombatTileWithLoneClanDoesNotFight() {
        // Tirada de 0 sobre una casilla de pelea con un solo clan presente: el efecto
        // se aplica pero los aliados no se hieren entre si, asi que no hay combate.
        Game game = GameTestSupport.newGame(ClanType.LIU_KANG);
        Fighter fighter = GameTestSupport.place(game, "LIU_KANG-1", 2, 2); // bosque oscuro, sin enemigos
        InMemoryGameEventLog log = new InMemoryGameEventLog();

        processor(new QueueDiceRoller(0)).executeTurn(game, fighter, DiceChoice.DEFAULT, log);

        assertThat(fighter.getPosition()).isEqualTo(2);
        assertThat(log.getEvents()).noneMatch(e -> e.type() == GameEventType.COMBAT);
        assertThat(log.getEvents()).noneMatch(e -> e.type() == GameEventType.FORCED_RETREAT);
    }
}
