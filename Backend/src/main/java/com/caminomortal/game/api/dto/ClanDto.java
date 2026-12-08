package com.caminomortal.game.api.dto;

import java.util.List;

/**
 * Representacion de un clan para el frontend.
 *
 * @param type        tipo de clan (nombre del enum)
 * @param displayName nombre legible
 * @param fighterType descripcion del tipo de luchador
 * @param lives       vidas restantes
 * @param human       true si lo controla el jugador humano
 * @param eliminated  true si se quedo sin vidas
 * @param fighters    luchadores del clan
 */
public record ClanDto(
        String type,
        String displayName,
        String fighterType,
        int lives,
        boolean human,
        boolean eliminated,
        List<FighterDto> fighters) {
}
