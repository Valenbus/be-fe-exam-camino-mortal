package com.caminomortal.game.domain.model;

import com.caminomortal.game.domain.model.enums.TileType;

/**
 * Una casilla del tablero: solo conoce su indice y su tipo.
 *
 * <p>La casilla es intencionalmente "tonta": todo el comportamiento vive en la
 * estrategia {@code TileEffect} asociada al {@link TileType}. Asi, agregar nuevas
 * reglas no implica tocar esta clase.</p>
 *
 * @param index posicion de la casilla en el tablero (0 = aldea de inicio)
 * @param type  tipo de terreno de la casilla
 */
public record Tile(int index, TileType type) {
}
