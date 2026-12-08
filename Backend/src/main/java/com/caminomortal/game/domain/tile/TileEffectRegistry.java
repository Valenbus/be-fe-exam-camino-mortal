package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.model.enums.TileType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Registro de estrategias de casilla (patron Registry sobre Strategy).
 *
 * <p>Spring inyecta automaticamente todos los beans que implementan
 * {@link TileEffect}, y este registro los indexa por su {@link TileType}. Gracias a
 * esto, agregar un nuevo terreno solo requiere crear una clase {@code @Component}
 * que implemente {@code TileEffect}: queda registrada sin tocar este codigo
 * (principio Open/Closed).</p>
 */
@Component
public class TileEffectRegistry {

    private final Map<TileType, TileEffect> effects = new EnumMap<>(TileType.class);

    /**
     * @param tileEffects todas las estrategias de casilla disponibles
     */
    public TileEffectRegistry(List<TileEffect> tileEffects) {
        for (TileEffect effect : tileEffects) {
            TileEffect previous = effects.put(effect.type(), effect);
            if (previous != null) {
                throw new IllegalStateException(
                        "Hay mas de un efecto registrado para el tipo de casilla " + effect.type());
            }
        }
    }

    /**
     * Devuelve la estrategia correspondiente a un tipo de casilla.
     *
     * @param type tipo de casilla
     * @return la estrategia de efecto
     * @throws IllegalStateException si no hay efecto registrado para ese tipo
     */
    public TileEffect effectFor(TileType type) {
        TileEffect effect = effects.get(type);
        if (effect == null) {
            throw new IllegalStateException("No hay efecto registrado para la casilla " + type);
        }
        return effect;
    }
}
