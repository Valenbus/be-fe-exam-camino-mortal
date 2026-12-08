package com.caminomortal.game.domain.model;

import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.GamePhase;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Estado completo de una partida del Camino Mortal.
 *
 * <p>Es el agregado raiz del dominio: contiene el tablero, los clanes, el orden de
 * turnos y la fase actual. No contiene logica de reglas (eso vive en el motor y en
 * las estrategias); expone solo consultas y mutaciones basicas de estado.</p>
 */
public class Game {

    private final UUID id;
    private final Board board;
    private final List<Clan> clans;
    private final ClanType humanClan;
    private final int maxRounds;

    private GamePhase phase;
    private List<ClanType> turnOrder;
    private int currentTurnIndex;
    private int round;
    private ClanType winner;

    /**
     * @param id        identificador unico de la partida
     * @param board     tablero
     * @param clans     clanes participantes
     * @param humanClan tipo de clan controlado por el jugador humano
     * @param maxRounds tope de rondas antes de cerrar por desempate si nadie vence al Warden
     */
    public Game(UUID id, Board board, List<Clan> clans, ClanType humanClan, int maxRounds) {
        this.id = id;
        this.board = board;
        this.clans = new ArrayList<>(clans);
        this.humanClan = humanClan;
        this.maxRounds = maxRounds;
        this.phase = GamePhase.SETUP;
        this.turnOrder = new ArrayList<>();
        this.currentTurnIndex = 0;
        this.round = 1;
    }

    /** @return el clan al que le toca jugar segun el orden de turnos. */
    public ClanType currentClanType() {
        return turnOrder.get(currentTurnIndex);
    }

    /** @return el clan cuyo turno es actualmente. */
    public Clan currentClan() {
        return clan(currentClanType());
    }

    /**
     * Busca un clan por su tipo.
     *
     * @param type tipo de clan
     * @return el clan correspondiente
     */
    public Clan clan(ClanType type) {
        return clans.stream()
                .filter(c -> c.getType() == type)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Clan no encontrado: " + type));
    }

    /** @return el clan controlado por el jugador humano. */
    public Clan humanClan() {
        return clan(humanClan);
    }

    /**
     * Busca un luchador por su id en cualquier clan.
     *
     * @param fighterId id del luchador
     * @return el luchador, si existe
     */
    public Optional<Fighter> fighterById(String fighterId) {
        return clans.stream()
                .flatMap(c -> c.getFighters().stream())
                .filter(f -> f.getId().equals(fighterId))
                .findFirst();
    }

    /**
     * Devuelve todos los luchadores ubicados en una posicion del tablero.
     *
     * @param position posicion consultada
     * @return luchadores en esa casilla (de cualquier clan)
     */
    public List<Fighter> fightersAt(int position) {
        return clans.stream()
                .flatMap(c -> c.getFighters().stream())
                .filter(f -> f.getPosition() == position)
                .toList();
    }

    /** @return los clanes que aun conservan vidas. */
    public List<Clan> aliveClans() {
        return clans.stream().filter(c -> !c.isEliminated()).toList();
    }

    public UUID getId() {
        return id;
    }

    public Board getBoard() {
        return board;
    }

    public List<Clan> getClans() {
        return clans;
    }

    public ClanType getHumanClanType() {
        return humanClan;
    }

    public int getMaxRounds() {
        return maxRounds;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public List<ClanType> getTurnOrder() {
        return turnOrder;
    }

    public void setTurnOrder(List<ClanType> turnOrder) {
        this.turnOrder = new ArrayList<>(turnOrder);
    }

    public int getCurrentTurnIndex() {
        return currentTurnIndex;
    }

    public void setCurrentTurnIndex(int currentTurnIndex) {
        this.currentTurnIndex = currentTurnIndex;
    }

    public int getRound() {
        return round;
    }

    public void incrementRound() {
        this.round++;
    }

    public Optional<ClanType> getWinner() {
        return Optional.ofNullable(winner);
    }

    public void setWinner(ClanType winner) {
        this.winner = winner;
    }

    public boolean isFinished() {
        return phase == GamePhase.FINISHED;
    }
}
