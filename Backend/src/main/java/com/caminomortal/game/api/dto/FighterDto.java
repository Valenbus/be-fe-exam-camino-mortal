package com.caminomortal.game.api.dto;

/**
 * Representacion de un luchador para el frontend.
 *
 * @param id          identificador unico
 * @param clan        tipo de clan (nombre del enum)
 * @param number      numero del luchador dentro del clan
 * @param name        nombre legible
 * @param position    casilla actual
 * @param status      estado (ACTIVE / TRAPPED_IN_SWAMP)
 * @param selectable  true si puede ser elegido (no esta atrapado)
 */
public record FighterDto(
        String id,
        String clan,
        int number,
        String name,
        int position,
        String status,
        boolean selectable) {
}
