package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.event.InMemoryGameEventLog;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.GameConstants;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.GamePhase;
import com.caminomortal.testutil.QueueDiceRoller;
import org.junit.jupiter.api.Test;

import static com.caminomortal.testutil.GameTestSupport.context;
import static com.caminomortal.testutil.GameTestSupport.newGame;
import static com.caminomortal.testutil.GameTestSupport.place;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de las estrategias de casilla (la "ley" de cada terreno).
 */
class TileEffectTest {

    private final InMemoryGameEventLog log = new InMemoryGameEventLog();

    // ---- Aldea y llanura: sin efecto ----

    @Test
    void startVillageDoesNothing() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter f = place(game, "LIU_KANG-1", 0, 0);
        new StartVillageEffect().apply(context(game, f, new QueueDiceRoller(), log, null));
        assertThat(log.getEvents()).isEmpty();
        assertThat(new StartVillageEffect().type()).isEqualTo(com.caminomortal.game.domain.model.enums.TileType.START);
    }

    @Test
    void safePlainsDoesNothing() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter f = place(game, "LIU_KANG-1", 1, 0);
        new SafePlainsEffect().apply(context(game, f, new QueueDiceRoller(), log, null));
        assertThat(log.getEvents()).isEmpty();
        assertThat(new SafePlainsEffect().type()).isEqualTo(com.caminomortal.game.domain.model.enums.TileType.SAFE_PLAINS);
    }

    // ---- Bosque oscuro ----

    @Test
    void darkForestNoCombatWithSingleClan() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter f = place(game, "LIU_KANG-1", 5, 2);
        new DarkForestEffect().apply(context(game, f, new QueueDiceRoller(), log, null));
        assertThat(log.getEvents()).isEmpty();
        assertThat(f.getPosition()).isEqualTo(5);
    }

    @Test
    void darkForestLosersRetreatToWinnerArrivalTileWhenMoverWins() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter winner = place(game, "LIU_KANG-1", 5, 2); // mover, llego desde la casilla 2
        Fighter loser = place(game, "RAIDEN-1", 5, 3);

        // LIU_KANG tira 4, RAIDEN tira 1 -> gana el mover.
        new DarkForestEffect().apply(context(game, winner, new QueueDiceRoller(4, 1), log, null));

        assertThat(loser.getPosition()).isEqualTo(2); // retrocede a la casilla de la que llego el vencedor
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.FORCED_RETREAT);
    }

    @Test
    void darkForestMoverCanLoseAndRetreat() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter alreadyThere = place(game, "LIU_KANG-1", 5, 1);
        Fighter mover = place(game, "RAIDEN-1", 5, 4); // mover pertenece a RAIDEN

        // Orden de clanes: LIU primero. LIU tira 4, RAIDEN 1 -> gana LIU (el mover pierde).
        new DarkForestEffect().apply(context(game, mover, new QueueDiceRoller(4, 1), log, null));

        assertThat(mover.getPosition()).isEqualTo(1); // retrocede a la casilla de origen del vencedor
        assertThat(alreadyThere.getPosition()).isEqualTo(5);
    }

    // ---- Fortaleza del Nether ----

    @Test
    void netherFortressLosersLoseLivesAndRespawn() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter winner = place(game, "LIU_KANG-1", 7, 6);
        Fighter loserA = place(game, "RAIDEN-1", 7, 6);
        Fighter loserB = place(game, "RAIDEN-2", 7, 6);
        int livesBefore = game.clan(ClanType.RAIDEN).getLives();

        // LIU tira 4; RAIDEN tira dos dados (1+1=2) -> pierde RAIDEN.
        new NetherFortressEffect().apply(context(game, winner, new QueueDiceRoller(4, 1, 1), log, null));

        assertThat(game.clan(ClanType.RAIDEN).getLives()).isEqualTo(livesBefore - 2);
        assertThat(loserA.getPosition()).isEqualTo(GameConstants.START_TILE);
        assertThat(loserB.getPosition()).isEqualTo(GameConstants.START_TILE);
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.LIFE_LOST);
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.RESPAWN);
    }

    @Test
    void netherFortressEliminatesClanWhenOutOfLives() {
        Game game = newGame(ClanType.LIU_KANG);
        // RAIDEN con una sola vida y un solo luchador en la casilla.
        game.clan(ClanType.RAIDEN).loseLives(4);
        Fighter winner = place(game, "LIU_KANG-1", 7, 6);
        place(game, "RAIDEN-1", 7, 6);

        new NetherFortressEffect().apply(context(game, winner, new QueueDiceRoller(4, 1), log, null));

        assertThat(game.clan(ClanType.RAIDEN).isEliminated()).isTrue();
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.CLAN_ELIMINATED);
    }

    @Test
    void netherFortressNoCombatWithSingleClan() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter f = place(game, "LIU_KANG-1", 7, 6);
        new NetherFortressEffect().apply(context(game, f, new QueueDiceRoller(), log, null));
        assertThat(log.getEvents()).isEmpty();
    }

    // ---- Pantano de slime ----

    @Test
    void swampTrapsLoneNewcomer() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter f = place(game, "LIU_KANG-1", 4, 0);
        new SwampEffect().apply(context(game, f, new QueueDiceRoller(), log, noopMover()));
        assertThat(f.isTrapped()).isTrue();
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.SWAMP_TRAP);
    }

    @Test
    void swampAllyArrivalTrapsNewcomerAndFreesAlly() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter trapped = place(game, "LIU_KANG-1", 4, 0);
        trapped.trapInSwamp();
        Fighter newcomer = place(game, "LIU_KANG-2", 4, 0);

        boolean[] moverCalled = {false};
        Mover mover = (g, fighter, steps, choice, events) -> moverCalled[0] = true;
        // El aliado liberado escapa tirando el dado de camino (valor 3).
        new SwampEffect().apply(context(game, newcomer, new QueueDiceRoller(3), log, mover));

        assertThat(newcomer.isTrapped()).isTrue();
        assertThat(trapped.isTrapped()).isFalse();
        assertThat(moverCalled[0]).isTrue();
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.SWAMP_ESCAPE);
    }

    @Test
    void swampEnemyArrivalCombatWinnerEscapesLoserTrapped() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter trappedEnemy = place(game, "RAIDEN-1", 4, 0);
        trappedEnemy.trapInSwamp();
        Fighter newcomer = place(game, "LIU_KANG-1", 4, 0);

        boolean[] moverCalled = {false};
        Mover mover = (g, fighter, steps, choice, events) -> moverCalled[0] = true;
        // Orden de clanes: LIU primero. LIU tira 4 (combate), RAIDEN 1 -> gana LIU; luego escape tira 2.
        new SwampEffect().apply(context(game, newcomer, new QueueDiceRoller(4, 1, 2), log, mover));

        assertThat(newcomer.isTrapped()).isFalse();      // el vencedor escapa
        assertThat(trappedEnemy.isTrapped()).isTrue();   // el vencido queda atrapado
        assertThat(moverCalled[0]).isTrue();
    }

    @Test
    void swampThreeClanCombatWinnerEscapesAndBothLosersStayTrapped() {
        // Caso de borde: dos clanes enemigos ya estaban atrapados y llega un tercero.
        // Se resuelve como un combate a varias bandas; solo el clan vencedor escapa.
        Game game = newGame(ClanType.LIU_KANG);
        Fighter trappedA = place(game, "RAIDEN-1", 4, 0);
        trappedA.trapInSwamp();
        Fighter trappedB = place(game, "SUB_ZERO-1", 4, 0);
        trappedB.trapInSwamp();
        Fighter newcomer = place(game, "LIU_KANG-1", 4, 0);

        boolean[] moverCalled = {false};
        Mover mover = (g, fighter, steps, choice, events) -> moverCalled[0] = true;
        // Combate a 3 bandas: LIU 4, RAIDEN 2, SUB_ZERO 1 -> gana LIU; luego escapa tirando 2.
        new SwampEffect().apply(context(game, newcomer, new QueueDiceRoller(4, 2, 1, 2), log, mover));

        assertThat(newcomer.isTrapped()).isFalse();   // el vencedor escapa
        assertThat(trappedA.isTrapped()).isTrue();    // los dos perdedores quedan atrapados
        assertThat(trappedB.isTrapped()).isTrue();
        assertThat(moverCalled[0]).isTrue();
    }

    // ---- El End ----

    @Test
    void endFighterDefeatsWardenAndWinsGame() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter f = place(game, "LIU_KANG-1", GameConstants.END_TILE, 28);

        // Luchador 15 vs Warden 6 (caras del d8 de pelea).
        new EndTileEffect().apply(context(game, f, new QueueDiceRoller(5, 5, 5, 2, 2, 2), log, null));

        assertThat(game.getPhase()).isEqualTo(GamePhase.FINISHED);
        assertThat(game.getWinner()).contains(ClanType.LIU_KANG);
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.GAME_OVER);
    }

    @Test
    void endWardenDefeatsFighterLosesLifeAndRespawns() {
        Game game = newGame(ClanType.LIU_KANG);
        Fighter f = place(game, "LIU_KANG-1", GameConstants.END_TILE, 28);
        int livesBefore = game.clan(ClanType.LIU_KANG).getLives();

        // Luchador 6 vs Warden 15.
        new EndTileEffect().apply(context(game, f, new QueueDiceRoller(2, 2, 2, 5, 5, 5), log, null));

        assertThat(game.getPhase()).isNotEqualTo(GamePhase.FINISHED);
        assertThat(game.clan(ClanType.LIU_KANG).getLives()).isEqualTo(livesBefore - 1);
        assertThat(f.getPosition()).isEqualTo(GameConstants.START_TILE);
    }

    @Test
    void endWardenEliminatesClanOnLastLife() {
        Game game = newGame(ClanType.LIU_KANG);
        game.clan(ClanType.LIU_KANG).loseLives(4); // queda una vida
        Fighter f = place(game, "LIU_KANG-1", GameConstants.END_TILE, 28);

        new EndTileEffect().apply(context(game, f, new QueueDiceRoller(2, 2, 2, 5, 5, 5), log, null));

        assertThat(game.clan(ClanType.LIU_KANG).isEliminated()).isTrue();
        assertThat(log.getEvents()).anyMatch(e -> e.type() == GameEventType.CLAN_ELIMINATED);
    }

    private Mover noopMover() {
        return (game, fighter, steps, choice, events) -> {
            // sin efecto en este test
        };
    }
}
