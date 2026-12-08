package com.caminomortal.game.domain.combat;

/**
 * Resultado del duelo final contra el Warden, el guardian del End.
 *
 * @param fighterWon   true si el luchador supero al Warden
 * @param fighterTotal suma de los tres dados del luchador en la tirada decisiva
 * @param wardenTotal  suma de los tres dados del Warden en la tirada decisiva
 */
public record DuelResult(boolean fighterWon, int fighterTotal, int wardenTotal) {
}
