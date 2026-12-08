package com.caminomortal.game.domain.engine;

import com.caminomortal.game.domain.model.Board;
import com.caminomortal.game.domain.model.GameConstants;
import com.caminomortal.game.domain.model.Tile;
import com.caminomortal.game.domain.model.enums.TileType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Construye el tablero del Camino Mortal.
 *
 * <p>La disposicion del terreno esta centralizada aqui: cambiarla (o crear variantes
 * con otros recorridos) no afecta al resto del sistema. La casilla 0 es siempre la
 * aldea de inicio y la ultima ({@link GameConstants#END_TILE}) es el End.</p>
 */
@Component
public class BoardFactory {

    /**
     * Disposicion del sendero, casilla por casilla, desde la aldea (0) hasta el End.
     * Combina llanuras seguras, bosques oscuros, fortalezas del Nether y pantanos.
     */
    private static final TileType[] LAYOUT = {
            TileType.START,            // 0
            TileType.SAFE_PLAINS,      // 1
            TileType.DARK_FOREST,      // 2
            TileType.SAFE_PLAINS,      // 3
            TileType.SWAMP,            // 4
            TileType.DARK_FOREST,      // 5
            TileType.SAFE_PLAINS,      // 6
            TileType.NETHER_FORTRESS,  // 7
            TileType.DARK_FOREST,      // 8
            TileType.SAFE_PLAINS,      // 9
            TileType.SWAMP,            // 10
            TileType.DARK_FOREST,      // 11
            TileType.SAFE_PLAINS,      // 12
            TileType.DARK_FOREST,      // 13
            TileType.NETHER_FORTRESS,  // 14
            TileType.SAFE_PLAINS,      // 15
            TileType.SWAMP,            // 16
            TileType.DARK_FOREST,      // 17
            TileType.SAFE_PLAINS,      // 18
            TileType.DARK_FOREST,      // 19
            TileType.NETHER_FORTRESS,  // 20
            TileType.SAFE_PLAINS,      // 21
            TileType.SWAMP,            // 22
            TileType.DARK_FOREST,      // 23
            TileType.SAFE_PLAINS,      // 24
            TileType.DARK_FOREST,      // 25
            TileType.NETHER_FORTRESS,  // 26
            TileType.SAFE_PLAINS,      // 27
            TileType.SWAMP,            // 28
            TileType.DARK_FOREST,      // 29
            TileType.END               // 30
    };

    /**
     * @return un tablero nuevo con la disposicion por defecto
     */
    public Board createDefaultBoard() {
        List<Tile> tiles = new ArrayList<>(LAYOUT.length);
        for (int i = 0; i < LAYOUT.length; i++) {
            tiles.add(new Tile(i, LAYOUT[i]));
        }
        return new Board(tiles);
    }
}
