package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.model.enums.TileType;
import org.springframework.stereotype.Component;

/**
 * Aldea de inicio: cuna y refugio. No produce ningun efecto al llegar; es el lugar
 * donde nacen los guerreros y donde renacen los caidos.
 */
@Component
public class StartVillageEffect implements TileEffect {

    @Override
    public TileType type() {
        return TileType.START;
    }

    @Override
    public void apply(TileContext context) {
        // La aldea es un lugar seguro: no se desencadena ningun efecto.
    }
}
