package com.caminomortal.game.domain.model;

import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.FighterStatus;

/**
 * Un luchador del Camino Mortal. Pertenece a un clan y ocupa una casilla del tablero.
 *
 * <p>POJO puro de dominio (sin dependencias de Spring ni JPA) para que toda la
 * logica del juego sea unitariamente testeable sin levantar contexto alguno.</p>
 *
 * <p>Guarda {@code arrivedFrom}: la casilla desde la que llego a su posicion actual.
 * Esto es necesario para la ley del Bosque Oscuro, donde los perdedores son
 * arrastrados a "la casilla desde donde habia llegado el vencedor".</p>
 */
public class Fighter {

    private final String id;
    private final ClanType clan;
    private final int number;
    private int position;
    private int arrivedFrom;
    private FighterStatus status;

    /**
     * @param id       identificador unico del luchador (ej. "LIU_KANG-1")
     * @param clan     clan al que pertenece
     * @param number   numero del luchador dentro de su clan (1..4)
     * @param position casilla inicial (normalmente la aldea de inicio)
     */
    public Fighter(String id, ClanType clan, int number, int position) {
        this.id = id;
        this.clan = clan;
        this.number = number;
        this.position = position;
        this.arrivedFrom = position;
        this.status = FighterStatus.ACTIVE;
    }

    /**
     * Mueve el luchador a una nueva casilla, registrando desde donde venia.
     *
     * @param newPosition casilla destino
     */
    public void moveTo(int newPosition) {
        this.arrivedFrom = this.position;
        this.position = newPosition;
    }

    /**
     * Reubica al luchador en la aldea de inicio (renacer tras caer). Queda activo.
     */
    public void respawn() {
        this.arrivedFrom = this.position;
        this.position = GameConstants.START_TILE;
        this.status = FighterStatus.ACTIVE;
    }

    /** Marca al luchador como atrapado en el pantano. */
    public void trapInSwamp() {
        this.status = FighterStatus.TRAPPED_IN_SWAMP;
    }

    /** Libera al luchador del pantano. */
    public void freeFromSwamp() {
        this.status = FighterStatus.ACTIVE;
    }

    /** @return true si el luchador puede ser elegido por su lider (no esta atrapado). */
    public boolean isSelectable() {
        return status == FighterStatus.ACTIVE;
    }

    /** @return true si el luchador esta atrapado en el pantano. */
    public boolean isTrapped() {
        return status == FighterStatus.TRAPPED_IN_SWAMP;
    }

    /** @return nombre legible del luchador (ej. "Liu Kang #1"). */
    public String getName() {
        return clan.getDisplayName() + " #" + number;
    }

    public String getId() {
        return id;
    }

    public ClanType getClan() {
        return clan;
    }

    public int getNumber() {
        return number;
    }

    public int getPosition() {
        return position;
    }

    /** Asigna directamente la posicion sin registrar origen (uso interno de retrocesos forzados). */
    public void setPosition(int position) {
        this.position = position;
    }

    public int getArrivedFrom() {
        return arrivedFrom;
    }

    public void setArrivedFrom(int arrivedFrom) {
        this.arrivedFrom = arrivedFrom;
    }

    public FighterStatus getStatus() {
        return status;
    }
}
