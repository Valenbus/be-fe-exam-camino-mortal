package com.caminomortal.game.api;

import com.caminomortal.game.api.dto.CreateGameRequest;
import com.caminomortal.game.api.dto.GameStateResponse;
import com.caminomortal.game.api.dto.SubmitTurnRequest;
import com.caminomortal.game.api.dto.mapper.GameMapper;
import com.caminomortal.game.domain.dice.DiceChoice;
import com.caminomortal.game.service.GameApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

/**
 * API REST del juego. Todas las rutas requieren autenticacion (token Bearer) y
 * operan sobre la partida del usuario autenticado.
 *
 * <p>El controlador es delgado: delega toda la logica en
 * {@link GameApplicationService} y solo traduce a DTO mediante {@link GameMapper}.</p>
 */
@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameApplicationService gameService;
    private final GameMapper mapper;

    public GameController(GameApplicationService gameService, GameMapper mapper) {
        this.gameService = gameService;
        this.mapper = mapper;
    }

    /**
     * Crea una partida nueva para el usuario autenticado.
     *
     * @param request   clan elegido
     * @param principal usuario autenticado
     * @return estado inicial de la partida
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameStateResponse createGame(@Valid @RequestBody CreateGameRequest request, Principal principal) {
        return mapper.toResponse(gameService.createGame(request.clan(), principal.getName()));
    }

    /**
     * Devuelve el estado actual de una partida del usuario.
     *
     * @param id        id de la partida
     * @param principal usuario autenticado
     * @return estado de la partida
     */
    @GetMapping("/{id}")
    public GameStateResponse getGame(@PathVariable UUID id, Principal principal) {
        return mapper.toResponse(gameService.getGame(id, principal.getName()));
    }

    /**
     * Procesa el turno del jugador moviendo el luchador elegido.
     *
     * @param id        id de la partida
     * @param request   luchador elegido
     * @param principal usuario autenticado
     * @return nuevo estado de la partida con los eventos de la ronda
     */
    @PostMapping("/{id}/turns")
    public GameStateResponse submitTurn(@PathVariable UUID id,
                                        @Valid @RequestBody SubmitTurnRequest request,
                                        Principal principal) {
        DiceChoice choice = DiceChoice.of(request.pathDie(), request.battleDie());
        return mapper.toResponse(gameService.submitTurn(id, request.fighterId(), choice, principal.getName()));
    }
}
