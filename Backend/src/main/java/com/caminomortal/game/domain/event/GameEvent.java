package com.caminomortal.game.domain.event;

import com.caminomortal.game.domain.model.enums.ClanType;

/**
 * Un evento ocurrido durante la partida (una linea del "relato" de la ronda).
 *
 * <p>Los campos opcionales (dado, casillas) son {@code null} cuando no aplican al
 * tipo de evento. Se construye mediante {@link #builder(GameEventType)} para no
 * tener que pasar todos los argumentos en cada caso.</p>
 *
 * @param round      numero de ronda en que ocurrio
 * @param type       tipo de evento
 * @param clan       clan protagonista (puede ser null)
 * @param fighterId  luchador protagonista (puede ser null)
 * @param message    descripcion legible del evento
 * @param diceValue  valor de dado asociado (puede ser null)
 * @param fromTile   casilla de origen (puede ser null)
 * @param toTile     casilla de destino (puede ser null)
 */
public record GameEvent(
        int round,
        GameEventType type,
        ClanType clan,
        String fighterId,
        String message,
        Integer diceValue,
        Integer fromTile,
        Integer toTile) {

    /**
     * Crea un constructor fluido para un tipo de evento.
     *
     * @param type tipo de evento
     * @return un builder
     */
    public static Builder builder(GameEventType type) {
        return new Builder(type);
    }

    /** Builder fluido de {@link GameEvent}. */
    public static final class Builder {
        private final GameEventType type;
        private int round;
        private ClanType clan;
        private String fighterId;
        private String message = "";
        private Integer diceValue;
        private Integer fromTile;
        private Integer toTile;

        private Builder(GameEventType type) {
            this.type = type;
        }

        public Builder round(int round) {
            this.round = round;
            return this;
        }

        public Builder clan(ClanType clan) {
            this.clan = clan;
            return this;
        }

        public Builder fighter(String fighterId) {
            this.fighterId = fighterId;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder dice(Integer diceValue) {
            this.diceValue = diceValue;
            return this;
        }

        public Builder from(Integer fromTile) {
            this.fromTile = fromTile;
            return this;
        }

        public Builder to(Integer toTile) {
            this.toTile = toTile;
            return this;
        }

        public GameEvent build() {
            return new GameEvent(round, type, clan, fighterId, message, diceValue, fromTile, toTile);
        }
    }
}
