package com.caminomortal.game.api.dto;

/**
 * Representacion de una casilla del tablero para el frontend.
 *
 * @param index       posicion de la casilla
 * @param type        tipo de casilla (nombre del enum)
 * @param displayName nombre legible del terreno
 */
public record TileDto(int index, String type, String displayName) {
}
