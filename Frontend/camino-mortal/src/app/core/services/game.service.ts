import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { BattleDieName, ClanTypeName, PathDieName } from '../models/enums';
import { CreateGameRequest, GameStateResponse, SubmitTurnRequest } from '../models/game.models';

/**
 * Servicio del juego. Consume la API del backend mediante HttpClient y devuelve
 * Observables tipados. No contiene logica de reglas: el backend resuelve todo.
 */
@Injectable({ providedIn: 'root' })
export class GameService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);

  /**
   * Crea una partida nueva para el clan elegido.
   *
   * @param clan clan que controlara el jugador
   * @return el estado inicial de la partida
   */
  createGame(clan: ClanTypeName): Observable<GameStateResponse> {
    const body: CreateGameRequest = { clan };
    return this.http.post<GameStateResponse>(`${this.baseUrl}/games`, body);
  }

  /**
   * Obtiene el estado actual de una partida.
   *
   * @param gameId id de la partida
   * @return el estado de la partida
   */
  getState(gameId: string): Observable<GameStateResponse> {
    return this.http.get<GameStateResponse>(`${this.baseUrl}/games/${gameId}`);
  }

  /**
   * Envia el turno del jugador moviendo un luchador.
   *
   * @param gameId    id de la partida
   * @param fighterId luchador elegido
   * @param pathDie   dado de camino elegido para mover
   * @param battleDie dado de pelea elegido como atacante
   * @return el nuevo estado de la partida con los eventos de la ronda
   */
  submitTurn(
    gameId: string,
    fighterId: string,
    pathDie: PathDieName,
    battleDie: BattleDieName,
  ): Observable<GameStateResponse> {
    const body: SubmitTurnRequest = { fighterId, pathDie, battleDie };
    return this.http.post<GameStateResponse>(`${this.baseUrl}/games/${gameId}/turns`, body);
  }
}
