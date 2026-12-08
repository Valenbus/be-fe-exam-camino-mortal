package com.caminomortal.game.api.dto;

/**
 * Representacion de un evento de la partida para el frontend (una linea del relato).
 *
 * @param round     ronda en que ocurrio
 * @param type      tipo de evento (nombre del enum)
 * @param clan      clan protagonista (puede ser null)
 * @param fighterId luchador protagonista (puede ser null)
 * @param message   descripcion legible
 * @param diceValue valor de dado asociado (puede ser null)
 * @param fromTile  casilla de origen (puede ser null)
 * @param toTile    casilla de destino (puede ser null)
 */
public record GameEventDto(
        int round,
        String type,
        String clan,
        String fighterId,
        String message,
        Integer diceValue,
        Integer fromTile,
        Integer toTile) {
}
