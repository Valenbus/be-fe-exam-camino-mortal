package com.caminomortal.game.domain.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementacion simple de {@link GameEventSink} que acumula los eventos en una
 * lista en memoria, en orden de ocurrencia.
 *
 * <p>Se crea uno nuevo por cada lote de turnos (turno del humano + turnos de los
 * bots hasta volver al humano) para devolver al frontend exactamente lo que paso
 * en esa ronda.</p>
 */
public class InMemoryGameEventLog implements GameEventSink {

    private final List<GameEvent> events = new ArrayList<>();

    @Override
    public void publish(GameEvent event) {
        events.add(event);
    }

    /** @return la lista de eventos registrados (solo lectura). */
    public List<GameEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }
}
