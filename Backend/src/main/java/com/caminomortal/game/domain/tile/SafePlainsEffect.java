package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.model.enums.TileType;
import org.springframework.stereotype.Component;

/**
 * Llanura segura: tierra de paz absoluta. No hay combates ni efectos negativos de
 * ningun tipo, solo el viento entre la hierba.
 */
@Component
public class SafePlainsEffect implements TileEffect {

    @Override
    public TileType type() {
        return TileType.SAFE_PLAINS;
    }

    @Override
    public void apply(TileContext context) {
        // Zona de paz: no ocurre nada al llegar.
    }
}
