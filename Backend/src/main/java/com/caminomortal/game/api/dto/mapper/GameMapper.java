package com.caminomortal.game.api.dto.mapper;

import com.caminomortal.game.api.dto.ClanDto;
import com.caminomortal.game.api.dto.FighterDto;
import com.caminomortal.game.api.dto.GameEventDto;
import com.caminomortal.game.api.dto.GameStateResponse;
import com.caminomortal.game.api.dto.TileDto;
import com.caminomortal.game.domain.event.GameEvent;
import com.caminomortal.game.domain.model.Clan;
import com.caminomortal.game.domain.model.Fighter;
import com.caminomortal.game.domain.model.Game;
import com.caminomortal.game.domain.model.enums.ClanType;
import com.caminomortal.game.domain.model.enums.GamePhase;
import com.caminomortal.game.session.GameSession;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Traduce el modelo de dominio a los DTO que consume el frontend. Mantiene las
 * preocupaciones de presentacion fuera del motor del juego.
 */
@Component
public class GameMapper {

    /**
     * Convierte una sesion de partida en su representacion para el frontend.
     *
     * @param session sesion de partida
     * @return el estado completo de la partida con los eventos de la ultima ronda
     */
    public GameStateResponse toResponse(GameSession session) {
        Game game = session.getGame();
        boolean hasOrder = !game.getTurnOrder().isEmpty();

        boolean awaitingHuman = hasOrder
                && game.getPhase() == GamePhase.IN_PROGRESS
                && game.currentClanType() == game.getHumanClanType()
                && !game.humanClan().isEliminated();

        String currentClan = (hasOrder && !game.isFinished())
                ? game.currentClanType().name()
                : null;

        return new GameStateResponse(
                game.getId().toString(),
                game.getPhase().name(),
                game.getRound(),
                game.getTurnOrder().stream().map(ClanType::name).toList(),
                currentClan,
                awaitingHuman,
                game.getWinner().map(ClanType::name).orElse(null),
                toBoard(game),
                toClans(game),
                toEvents(session.getLastEvents()));
    }

    private List<TileDto> toBoard(Game game) {
        return game.getBoard().getTiles().stream()
                .map(tile -> new TileDto(tile.index(), tile.type().name(), tile.type().getDisplayName()))
                .toList();
    }

    private List<ClanDto> toClans(Game game) {
        return game.getClans().stream()
                .map(clan -> toClanDto(game, clan))
                .toList();
    }

    private ClanDto toClanDto(Game game, Clan clan) {
        return new ClanDto(
                clan.getType().name(),
                clan.getType().getDisplayName(),
                clan.getType().getFighterType(),
                clan.getLives(),
                clan.getType() == game.getHumanClanType(),
                clan.isEliminated(),
                clan.getFighters().stream().map(this::toFighterDto).toList());
    }

    private FighterDto toFighterDto(Fighter fighter) {
        return new FighterDto(
                fighter.getId(),
                fighter.getClan().name(),
                fighter.getNumber(),
                fighter.getName(),
                fighter.getPosition(),
                fighter.getStatus().name(),
                fighter.isSelectable());
    }

    private List<GameEventDto> toEvents(List<GameEvent> events) {
        return events.stream()
                .map(e -> new GameEventDto(
                        e.round(),
                        e.type().name(),
                        e.clan() == null ? null : e.clan().name(),
                        e.fighterId(),
                        e.message(),
                        e.diceValue(),
                        e.fromTile(),
                        e.toTile()))
                .toList();
    }
}
