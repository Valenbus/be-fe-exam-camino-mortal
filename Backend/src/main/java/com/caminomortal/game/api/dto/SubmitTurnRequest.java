package com.caminomortal.game.api.dto;

import com.caminomortal.game.domain.dice.BattleDie;
import com.caminomortal.game.domain.dice.PathDie;
import jakarta.validation.constraints.NotBlank;

/**
 * Peticion para jugar un turno: el luchador que el jugador decide mover y los dados
 * que elige invocar (el de camino para moverse y el de pelea por si desata un
 * combate como atacante).
 *
 * <p>{@code pathDie} y {@code battleDie} son opcionales: si llegan nulos se usan los
 * dados por defecto ({@link com.caminomortal.game.domain.dice.DiceChoice#DEFAULT}).</p>
 *
 * @param fighterId id del luchador elegido
 * @param pathDie   dado de camino elegido para mover (opcional)
 * @param battleDie dado de pelea elegido como atacante (opcional)
 */
public record SubmitTurnRequest(@NotBlank String fighterId, PathDie pathDie, BattleDie battleDie) {
}
