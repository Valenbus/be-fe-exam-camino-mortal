import { BattleDieName, ClanTypeName, FighterStatus, GamePhase, PathDieName, TileType } from './enums';

/**
 * Modelos del juego (reflejan los DTO del backend). El frontend solo consume estos
 * datos para presentarlos; no contiene logica de reglas.
 */

/** Un luchador y su estado actual. */
export interface FighterDto {
  id: string;
  clan: ClanTypeName;
  number: number;
  name: string;
  position: number;
  status: FighterStatus;
  selectable: boolean;
}

/** Un clan, sus vidas y sus luchadores. */
export interface ClanDto {
  type: ClanTypeName;
  displayName: string;
  fighterType: string;
  lives: number;
  human: boolean;
  eliminated: boolean;
  fighters: FighterDto[];
}

/** Una casilla del tablero. */
export interface TileDto {
  index: number;
  type: TileType;
  displayName: string;
}

/** Un evento ocurrido durante la partida (una linea del relato). */
export interface GameEventDto {
  round: number;
  type: string;
  clan: ClanTypeName | null;
  fighterId: string | null;
  message: string;
  diceValue: number | null;
  fromTile: number | null;
  toTile: number | null;
}

/** Estado completo de la partida + eventos de la ultima ronda. */
export interface GameStateResponse {
  gameId: string;
  phase: GamePhase;
  round: number;
  turnOrder: ClanTypeName[];
  currentClan: ClanTypeName | null;
  awaitingHuman: boolean;
  winningClan: ClanTypeName | null;
  board: TileDto[];
  clans: ClanDto[];
  recentEvents: GameEventDto[];
}

/** Peticion para crear una partida. */
export interface CreateGameRequest {
  clan: ClanTypeName;
}

/** Peticion para jugar un turno: luchador a mover y dados elegidos. */
export interface SubmitTurnRequest {
  fighterId: string;
  /** Dado de camino elegido para mover. */
  pathDie: PathDieName;
  /** Dado de pelea elegido como atacante (por si el movimiento desata un combate). */
  battleDie: BattleDieName;
}
