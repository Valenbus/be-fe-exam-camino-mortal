package com.caminomortal.game.domain.model.enums;

/**
 * Tipos de casilla del Camino Mortal. Cada tipo tiene su propia "ley" implementada
 * por una estrategia {@code TileEffect} distinta.
 *
 * <p>Este enum es, junto con las estrategias de efecto, el punto central de
 * extensibilidad del juego: incorporar un nuevo terreno consiste en agregar una
 * constante aqui y una nueva clase de efecto, sin modificar el codigo existente
 * (principio Open/Closed).</p>
 */
public enum TileType {

    /** Aldea de inicio: cuna y refugio. Aqui nacen los guerreros y regresan los caidos. */
    START("Aldea de inicio"),

    /** Llanura segura: paz absoluta, sin combates ni efectos negativos. */
    SAFE_PLAINS("Llanura segura"),

    /** Bosque oscuro: primera zona de pelea; los perdedores retroceden. */
    DARK_FOREST("Bosque oscuro"),

    /** Fortaleza del Nether: zona de muerte subita; los perdedores vuelven a la aldea y pierden vidas. */
    NETHER_FORTRESS("Fortaleza del Nether"),

    /** Pantano de slime: atrapa al luchador hasta que llegue otro y lo libere. */
    SWAMP("Pantano de slime"),

    /** El End: isla flotante final donde aguarda el Warden. Duelo individual decisivo. */
    END("El End");

    private final String displayName;

    TileType(String displayName) {
        this.displayName = displayName;
    }

    /** @return nombre legible de la casilla para mostrar en la interfaz. */
    public String getDisplayName() {
        return displayName;
    }
}
