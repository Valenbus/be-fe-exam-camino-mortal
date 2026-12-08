package com.caminomortal.game.domain.engine;

import com.caminomortal.common.exception.IllegalMoveException;
import com.caminomortal.game.domain.bot.BotStrategy;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.domain.dice.DiceRoller;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.event.GameEventSink;
import com.caminomortal.game.domain.event.GameEventType;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.GamePhase;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Motor del juego: orquesta el ciclo de turnos.
 *
 * <p>Coordina la creacion de la partida, el sorteo del destino, el turno del humano
 * y los turnos automaticos de los bots. Toda la logica de reglas concretas vive en
 * las estrategias (casillas, combate, bot); aqui solo se decide el flujo.</p>
 */
@Component
public class GameEngine {

    private final GameFactory gameFactory;
    private final TurnOrderService turnOrderService;
    private final TurnProcessor turnProcessor;
    private final BotStrategy botStrategy;
    private final WinConditionEvaluator winEvaluator;
    private final DiceRoller dice;

    public GameEngine(GameFactory gameFactory,
                      TurnOrderService turnOrderService,
                      TurnProcessor turnProcessor,
                      BotStrategy botStrategy,
                      WinConditionEvaluator winEvaluator,
                      DiceRoller dice) {
        this.gameFactory = gameFactory;
        this.turnOrderService = turnOrderService;
        this.turnProcessor = turnProcessor;
        this.botStrategy = botStrategy;
        this.winEvaluator = winEvaluator;
        this.dice = dice;
    }

    /**
     * Crea una partida, realiza el sorteo del destino y deja que jueguen los bots
     * que abren el turno hasta que le toque al jugador humano.
     *
     * @param humanClan clan del jugador humano
     * @param maxRounds tope de rondas
     * @param events    sumidero de eventos
     * @return la partida lista para que el humano juegue
     */
    public Game createAndStart(ClanType humanClan, int maxRounds, GameEventSink events) {
        Game game = gameFactory.createGame(humanClan, maxRounds);

        game.setPhase(GamePhase.ROLL_ORDER);
        List<ClanType> order = turnOrderService.determineOrder(
                game.getClans().stream().map(Clan::getType).toList(), dice, events);
        game.setTurnOrder(order);
        game.setCurrentTurnIndex(0);
        game.setPhase(GamePhase.IN_PROGRESS);

        autoPlayBots(game, events);
        return game;
    }

    /**
     * Procesa el turno del jugador humano: valida la jugada, mueve el luchador
     * elegido y luego deja que jueguen los bots hasta volver al humano o terminar.
     *
     * @param game      partida en curso
     * @param fighterId id del luchador elegido por el jugador
     * @param choice    dados elegidos por el jugador (camino y pelea como atacante)
     * @param events    sumidero de eventos
     */
    public void processHumanTurn(Game game, String fighterId, DiceChoice choice, GameEventSink events) {
        if (game.isFinished()) {
            throw new IllegalMoveException("La partida ya termino.");
        }
        if (game.getPhase() != GamePhase.IN_PROGRESS) {
            throw new IllegalMoveException("La partida no esta en curso.");
        }
        if (game.currentClanType() != game.getHumanClanType()) {
            throw new IllegalMoveException("No es el turno del jugador.");
        }

        Fighter fighter = game.fighterById(fighterId)
                .orElseThrow(() -> new IllegalMoveException("No existe el luchador: " + fighterId));
        if (fighter.getClan() != game.getHumanClanType()) {
            throw new IllegalMoveException("Ese luchador no pertenece a tu clan.");
        }
        if (!fighter.isSelectable()) {
            throw new IllegalMoveException("Ese luchador esta atrapado en el pantano y no puede ser elegido.");
        }

        playTurn(game, game.humanClan(), fighter, choice, events);
        if (game.isFinished()) {
            return;
        }
        advanceToNextActiveClan(game);
        autoPlayBots(game, events);
    }

    /** Juega un turno concreto (de humano o bot): anuncia el inicio y mueve el luchador. */
    private void playTurn(Game game, Clan clan, Fighter fighter, DiceChoice choice, GameEventSink events) {
        events.publish(GameEvent.builder(GameEventType.TURN_STARTED)
                .round(game.getRound())
                .clan(clan.getType())
                .fighter(fighter.getId())
                .message((clan.isBot() ? "[BOT] " : "") + clan.getType().getDisplayName()
                        + " mueve a " + fighter.getName() + ".")
                .build());
        turnProcessor.executeTurn(game, fighter, choice, events);
    }

    /**
     * Hace jugar a los bots automaticamente hasta que le toque al jugador humano
     * (si sigue en pie) o la partida termine.
     */
    private void autoPlayBots(Game game, GameEventSink events) {
        while (!game.isFinished()) {
            winEvaluator.evaluate(game, events);
            if (game.isFinished()) {
                break;
            }
            Clan current = game.currentClan();
            if (current.getType() == game.getHumanClanType() && !current.isEliminated()) {
                if (!current.selectableFighters().isEmpty()) {
                    break; // Le devolvemos el control al jugador humano.
                }
                // El humano no tiene luchadores elegibles (todos atrapados en el pantano):
                // saltea su turno para no trabar la partida. El tope de rondas garantiza el cierre.
                skipTurn(game, current, events);
            } else {
                runBotTurn(game, current, events);
            }
            if (game.isFinished()) {
                break;
            }
            advanceToNextActiveClan(game);
        }
    }

    /** Ejecuta el turno de un bot eligiendo luchador y dados segun su estrategia. */
    private void runBotTurn(Game game, Clan clan, GameEventSink events) {
        Optional<Fighter> fighter = botStrategy.chooseFighter(clan, game);
        if (fighter.isEmpty()) {
            skipTurn(game, clan, events);
            return;
        }
        DiceChoice choice = new DiceChoice(
                botStrategy.choosePathDie(clan, game), botStrategy.chooseBattleDie(clan, game));
        playTurn(game, clan, fighter.get(), choice, events);
    }

    /** Publica el salteo del turno de un clan que no tiene luchadores elegibles. */
    private void skipTurn(Game game, Clan clan, GameEventSink events) {
        events.publish(GameEvent.builder(GameEventType.TURN_SKIPPED)
                .round(game.getRound())
                .clan(clan.getType())
                .message(clan.getType().getDisplayName()
                        + " no tiene luchadores disponibles y saltea su turno.")
                .build());
    }

    /**
     * Avanza el turno al siguiente clan que aun conserve vidas, incrementando la
     * ronda al dar la vuelta completa al orden de turnos.
     */
    private void advanceToNextActiveClan(Game game) {
        int total = game.getTurnOrder().size();
        for (int i = 0; i < total; i++) {
            int next = game.getCurrentTurnIndex() + 1;
            if (next >= total) {
                next = 0;
                game.incrementRound();
            }
            game.setCurrentTurnIndex(next);
            if (!game.currentClan().isEliminated()) {
                return;
            }
        }
        // Ningun clan conserva vidas: la evaluacion de fin de partida cerrara la contienda.
    }
}
