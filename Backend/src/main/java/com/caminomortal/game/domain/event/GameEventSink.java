package com.caminomortal.game.domain.event;

/**
 * Sumidero de eventos del juego (patron Observer): el motor y las estrategias
 * publican eventos sin conocer quien los consume ni como se mostraran.
 *
 * <p>Desacopla el dominio de la presentacion: la UI recibe estos eventos para
 * narrar la ronda, pero el dominio no sabe nada de la UI.</p>
 */
public interface GameEventSink {

    /**
     * Registra un evento ocurrido en la partida.
     *
     * @param event evento a publicar
     */
    void publish(GameEvent event);
}
