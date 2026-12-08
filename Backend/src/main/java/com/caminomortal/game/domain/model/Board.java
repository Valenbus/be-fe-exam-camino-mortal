package com.caminomortal.game.domain.model;

import com.caminomortal.game.domain.model.enums.TileType;

import java.util.List;

/**
 * El tablero: el sendero maldito desde la aldea de inicio (casilla 0) hasta el
 * End (casilla final donde aguarda el Warden).
 *
 * <p>Es inmutable: el estado mutable (posiciones de luchadores) vive en
 * {@link Fighter}. El tablero solo describe el terreno.</p>
 */
public class Board {

    private final List<Tile> tiles;

    /**
     * @param tiles casillas ordenadas por indice; la posicion 0 debe ser la aldea
     *              y la ultima el End
     */
    public Board(List<Tile> tiles) {
        this.tiles = List.copyOf(tiles);
    }

    /**
     * Devuelve el tipo de terreno de una posicion. Si la posicion iguala o supera
     * el End, se considera que el luchador llego al End (regla: "se llegaba a el
     * cuando el movimiento de un luchador igualaba o superaba la casilla treinta").
     *
     * @param position posicion consultada
     * @return tipo de casilla correspondiente
     */
    public TileType typeAt(int position) {
        if (position >= GameConstants.END_TILE) {
            return TileType.END;
        }
        return tiles.get(position).type();
    }

    /**
     * Refleja una posicion contra los bordes del tablero, como si el camino rebotara
     * sobre si mismo. El End (casilla 30) no es una pared sino un espejo: si un
     * movimiento la supera, los pasos sobrantes se usan para retroceder desde ella.
     * Por eso un luchador solo termina en el End cuando cae alli exactamente, "ni un
     * paso de mas ni un paso de menos".
     *
     * <p>Ejemplo: desde la casilla 29 una tirada de 6 llega a 35, que rebota a 25
     * (29 -&gt; 30 -&gt; 29 -&gt; 28 -&gt; 27 -&gt; 26 -&gt; 25).</p>
     *
     * @param position posicion potencialmente fuera de rango
     * @return posicion reflejada dentro de {@code [START_TILE, END_TILE]}
     */
    public int reflect(int position) {
        int p = position;
        while (p < GameConstants.START_TILE || p > GameConstants.END_TILE) {
            if (p > GameConstants.END_TILE) {
                p = 2 * GameConstants.END_TILE - p;
            } else {
                p = 2 * GameConstants.START_TILE - p;
            }
        }
        return p;
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    /** @return cantidad total de casillas (incluida la aldea y el End). */
    public int size() {
        return tiles.size();
    }
}
