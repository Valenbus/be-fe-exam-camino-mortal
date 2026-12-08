package com.caminomortal.game.domain.model.enums;

/**
 * Los cuatro clanes (facciones) que recorren el Camino Mortal.
 *
 * <p>Cada clan agrupa cuatro luchadores del mismo tipo y comparte un total de
 * cinco vidas. Uno de los clanes es controlado por el jugador humano; los otros
 * tres son controlados por la maquina (bots) siguiendo exactamente las mismas reglas.</p>
 *
 * <p>Mantener los clanes como un enum cerrado simplifica la logica, pero la
 * arquitectura no depende de la cantidad: agregar un nuevo clan solo requiere
 * sumar una constante aqui.</p>
 */
public enum ClanType {

    /** Guerreros misticos de Liu Kang, con las manos envueltas en llamas palidas. */
    LIU_KANG("Liu Kang", "Guerreros misticos"),

    /** Guerreros dioses de Raiden, con rayos crepitando entre los dedos. */
    RAIDEN("Raiden", "Guerreros dioses"),

    /** Guerreros de hielo de Sub-Zero, que dejan escarcha en cada huella. */
    SUB_ZERO("Sub-Zero", "Guerreros de hielo"),

    /** Guerreros del fuego de Scorpion, cuyas miradas arden como brasas. */
    SCORPION("Scorpion", "Guerreros del fuego");

    private final String displayName;
    private final String fighterType;

    ClanType(String displayName, String fighterType) {
        this.displayName = displayName;
        this.fighterType = fighterType;
    }

    /** @return nombre legible del clan para mostrar en la interfaz. */
    public String getDisplayName() {
        return displayName;
    }

    /** @return descripcion del tipo de luchador del clan. */
    public String getFighterType() {
        return fighterType;
    }
}
