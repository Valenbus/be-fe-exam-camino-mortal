package com.caminomortal.game.api.dto;

import java.util.List;

/**
 * Estado completo de una partida que se devuelve al frontend, junto con los eventos
 * de la ultima ronda jugada.
 *
 * @param gameId        identificador de la partida
 * @param phase         fase actual (nombre del enum)
 * @param round         ronda actual
 * @param turnOrder     orden de turnos (nombres de clan)
 * @param currentClan   clan al que le toca jugar (nombre del enum)
 * @param awaitingHuman true si la partida espera una jugada del jugador humano
 * @param winningClan   clan campeon (null si la partida no termino)
 * @param board         casillas del tablero
 * @param clans         estado de cada clan y sus luchadores
 * @param recentEvents  eventos ocurridos en la ultima ronda
 */
public record GameStateResponse(
        String gameId,
        String phase,
        int round,
        List<String> turnOrder,
        String currentClan,
        boolean awaitingHuman,
        String winningClan,
        List<TileDto> board,
        List<ClanDto> clans,
        List<GameEventDto> recentEvents) {
}
