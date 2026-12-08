package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.model.Board;
import com.caminomortal.game.domain.model.GameConstants;
import com.caminomortal.game.domain.model.enums.TileType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BoardFactoryTest {

    @Test
    void buildsBoardWithStartAndEnd() {
        Board board = new BoardFactory().createDefaultBoard();

        assertThat(board.size()).isEqualTo(GameConstants.END_TILE + 1);
        assertThat(board.getTiles().get(0).type()).isEqualTo(TileType.START);
        assertThat(board.getTiles().get(GameConstants.END_TILE).type()).isEqualTo(TileType.END);
        assertThat(board.getTiles()).allSatisfy(tile -> assertThat(tile.type()).isNotNull());
    }

    @Test
    void containsEveryTerrainType() {
        Board board = new BoardFactory().createDefaultBoard();
        assertThat(board.getTiles()).extracting("type")
                .contains(TileType.SAFE_PLAINS, TileType.DARK_FOREST,
                        TileType.NETHER_FORTRESS, TileType.SWAMP);
    }
}
