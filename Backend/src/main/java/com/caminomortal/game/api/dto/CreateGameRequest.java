package com.caminomortal.game.api.dto;

import com.caminomortal.game.domain.model.enums.ClanType;
import jakarta.validation.constraints.NotNull;

/**
 * Peticion para crear una partida: el clan que controlara el jugador humano.
 *
 * @param clan tipo de clan elegido por el jugador
 */
public record CreateGameRequest(@NotNull ClanType clan) {
}
