package com.caminomortal.game.domain.bot;

import com.caminomortal.game.domain.dice.BattleDie;
import com.caminomortal.game.domain.dice.PathDie;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Optional;

/**
 * Estrategia de bot por defecto: heuristica simple y determinista que elige al
 * luchador elegible mas avanzado (mas cerca del End) para empujarlo hacia la
 * victoria. Ante empate de posicion, elige el de menor numero.
 *
 * <p>Para los dados invoca siempre el d4: el de camino (1 1 2 4) nunca saca 0 y
 * puede avanzar hasta 4, y el de pelea (1 3 3 5) es el de mayor valor esperado.
 * Ser determinista permite testear el comportamiento del bot sin aleatoriedad.</p>
 */
@Component
public class DefaultBotStrategy implements BotStrategy {

    @Override
    public Optional<Fighter> chooseFighter(Clan clan, Game game) {
        return clan.selectableFighters().stream()
                .max(Comparator.comparingInt(Fighter::getPosition)
                        .thenComparing(Comparator.comparingInt(Fighter::getNumber).reversed()));
    }

    @Override
    public PathDie choosePathDie(Clan clan, Game game) {
        return PathDie.D4;
    }

    @Override
    public BattleDie chooseBattleDie(Clan clan, Game game) {
        return BattleDie.D4;
    }
}
