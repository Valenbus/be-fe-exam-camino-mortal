package com.caminomortal.game.domain.model;

import com.caminomortal.game.domain.model.enums.ClanType;

import java.util.ArrayList;
import java.util.List;

/**
 * Un clan: cuatro luchadores del mismo tipo que comparten un total de vidas.
 *
 * <p>Las vidas pertenecen al equipo entero, no a un luchador en particular.
 * Caer en combate no consume una vida (el luchador renace); las vidas solo se
 * pierden en la Fortaleza del Nether y en el duelo contra el Warden.</p>
 *
 * <p>Un clan puede ser controlado por el jugador humano o por la maquina (bot).</p>
 */
public class Clan {

    private final ClanType type;
    private final List<Fighter> fighters;
    private final boolean bot;
    private int lives;

    /**
     * @param type     tipo de clan
     * @param fighters luchadores del clan (normalmente cuatro)
     * @param lives    vidas iniciales compartidas
     * @param bot      true si lo controla la maquina, false si lo controla el jugador
     */
    public Clan(ClanType type, List<Fighter> fighters, int lives, boolean bot) {
        this.type = type;
        this.fighters = new ArrayList<>(fighters);
        this.lives = lives;
        this.bot = bot;
    }

    /**
     * Resta vidas al clan, sin bajar de cero.
     *
     * @param amount cantidad de vidas a perder
     */
    public void loseLives(int amount) {
        this.lives = Math.max(0, this.lives - amount);
    }

    /** @return true si el clan se quedo sin vidas y queda fuera de la contienda. */
    public boolean isEliminated() {
        return lives <= 0;
    }

    /** @return los luchadores que el lider puede elegir este turno (los no atrapados). */
    public List<Fighter> selectableFighters() {
        return fighters.stream().filter(Fighter::isSelectable).toList();
    }

    /**
     * @return la posicion mas avanzada alcanzada por algun luchador del clan
     *         (usada como criterio de desempate al final de la partida).
     */
    public int furthestPosition() {
        return fighters.stream().mapToInt(Fighter::getPosition).max().orElse(0);
    }

    public ClanType getType() {
        return type;
    }

    public List<Fighter> getFighters() {
        return fighters;
    }

    public boolean isBot() {
        return bot;
    }

    public int getLives() {
        return lives;
    }
}
