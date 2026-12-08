package com.caminomortal.game.domain.model;

import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.FighterStatus;
import com.caminomortal.game.domain.model.enums.TileType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de los POJO de dominio: luchador, clan, tablero y partida.
 */
class DomainModelTest {

    private Fighter fighter(String id, ClanType clan, int number, int position) {
        return new Fighter(id, clan, number, position);
    }

    @Test
    void fighterMoveTracksOrigin() {
        Fighter f = fighter("LIU_KANG-1", ClanType.LIU_KANG, 1, 3);
        f.moveTo(8);
        assertThat(f.getPosition()).isEqualTo(8);
        assertThat(f.getArrivedFrom()).isEqualTo(3);
        assertThat(f.getName()).isEqualTo("Liu Kang #1");
    }

    @Test
    void fighterRespawnReturnsToStartAndActivates() {
        Fighter f = fighter("RAIDEN-2", ClanType.RAIDEN, 2, 12);
        f.trapInSwamp();
        assertThat(f.isTrapped()).isTrue();
        assertThat(f.isSelectable()).isFalse();

        f.respawn();
        assertThat(f.getPosition()).isEqualTo(GameConstants.START_TILE);
        assertThat(f.getStatus()).isEqualTo(FighterStatus.ACTIVE);
        assertThat(f.isSelectable()).isTrue();
    }

    @Test
    void fighterFreeFromSwampReactivates() {
        Fighter f = fighter("SUB_ZERO-1", ClanType.SUB_ZERO, 1, 5);
        f.trapInSwamp();
        f.freeFromSwamp();
        assertThat(f.isSelectable()).isTrue();
        f.setPosition(9);
        f.setArrivedFrom(4);
        assertThat(f.getPosition()).isEqualTo(9);
        assertThat(f.getArrivedFrom()).isEqualTo(4);
        assertThat(f.getClan()).isEqualTo(ClanType.SUB_ZERO);
        assertThat(f.getNumber()).isEqualTo(1);
        assertThat(f.getId()).isEqualTo("SUB_ZERO-1");
    }

    @Test
    void clanLosesLivesClampedAtZeroAndDetectsElimination() {
        Clan clan = new Clan(ClanType.SCORPION,
                List.of(fighter("SCORPION-1", ClanType.SCORPION, 1, 0)), 5, true);
        clan.loseLives(2);
        assertThat(clan.getLives()).isEqualTo(3);
        assertThat(clan.isEliminated()).isFalse();
        clan.loseLives(10);
        assertThat(clan.getLives()).isZero();
        assertThat(clan.isEliminated()).isTrue();
        assertThat(clan.isBot()).isTrue();
    }

    @Test
    void clanReportsSelectableFightersAndFurthestPosition() {
        Fighter a = fighter("RAIDEN-1", ClanType.RAIDEN, 1, 4);
        Fighter b = fighter("RAIDEN-2", ClanType.RAIDEN, 2, 10);
        b.trapInSwamp();
        Clan clan = new Clan(ClanType.RAIDEN, List.of(a, b), 5, false);
        assertThat(clan.selectableFighters()).containsExactly(a);
        assertThat(clan.furthestPosition()).isEqualTo(10);
    }

    @Test
    void boardReturnsTileTypeAndDetectsEnd() {
        Board board = boardOfThirtyOne();
        assertThat(board.typeAt(0)).isEqualTo(TileType.START);
        assertThat(board.typeAt(GameConstants.END_TILE)).isEqualTo(TileType.END);
        assertThat(board.typeAt(GameConstants.END_TILE + 5)).isEqualTo(TileType.END);
        assertThat(board.size()).isEqualTo(31);
    }

    @Test
    void boardReflectsPositionsBouncingAtTheEnd() {
        Board board = boardOfThirtyOne();
        assertThat(board.reflect(7)).isEqualTo(7);                       // dentro del rango: sin cambios
        assertThat(board.reflect(GameConstants.END_TILE)).isEqualTo(30); // exacto en el End
        assertThat(board.reflect(33)).isEqualTo(27);                     // rebota: 60 - 33
        assertThat(board.reflect(35)).isEqualTo(25);                     // ejemplo del sabio: 29 + 6
        assertThat(board.reflect(-3)).isEqualTo(3);                      // rebota contra la aldea
        assertThat(board.reflect(100)).isEqualTo(20);                    // rebotes multiples
    }

    @Test
    void gameExposesClansFightersAndTurnState() {
        Game game = sampleGame();
        assertThat(game.getClans()).hasSize(4);
        assertThat(game.humanClan().getType()).isEqualTo(ClanType.LIU_KANG);
        assertThat(game.fighterById("RAIDEN-3")).isPresent();
        assertThat(game.fighterById("UNKNOWN")).isEmpty();
        assertThat(game.fightersAt(0)).hasSize(16);
        assertThat(game.aliveClans()).hasSize(4);

        game.setTurnOrder(List.of(ClanType.LIU_KANG, ClanType.RAIDEN, ClanType.SUB_ZERO, ClanType.SCORPION));
        game.setCurrentTurnIndex(1);
        assertThat(game.currentClanType()).isEqualTo(ClanType.RAIDEN);
        assertThat(game.currentClan().getType()).isEqualTo(ClanType.RAIDEN);

        int before = game.getRound();
        game.incrementRound();
        assertThat(game.getRound()).isEqualTo(before + 1);

        game.setWinner(ClanType.LIU_KANG);
        assertThat(game.getWinner()).contains(ClanType.LIU_KANG);
        assertThat(game.getMaxRounds()).isPositive();
        assertThat(game.getBoard()).isNotNull();
        assertThat(game.getHumanClanType()).isEqualTo(ClanType.LIU_KANG);
    }

    @Test
    void enumsExposeDisplayMetadata() {
        assertThat(ClanType.LIU_KANG.getDisplayName()).isEqualTo("Liu Kang");
        assertThat(ClanType.SCORPION.getFighterType()).isNotBlank();
        assertThat(TileType.NETHER_FORTRESS.getDisplayName()).isNotBlank();
        assertThat(ClanType.values()).hasSize(4);
        assertThat(TileType.values()).contains(TileType.SWAMP, TileType.END);
    }

    @Test
    void tileRecordHoldsIndexAndType() {
        Tile tile = new Tile(7, TileType.NETHER_FORTRESS);
        assertThat(tile.index()).isEqualTo(7);
        assertThat(tile.type()).isEqualTo(TileType.NETHER_FORTRESS);
    }

    private Board boardOfThirtyOne() {
        return new com.caminomortal.game.domain.engine.BoardFactory().createDefaultBoard();
    }

    private Game sampleGame() {
        return new com.caminomortal.game.domain.engine.GameFactory(
                new com.caminomortal.game.domain.engine.BoardFactory())
                .createGame(ClanType.LIU_KANG, 200);
    }
}
