/**
 * Tipos enumerados que reflejan los enums del backend. Se modelan como uniones de
 * literales para mantener el frontend tipado sin duplicar logica.
 */

/** Tipos de casilla del tablero. */
export type TileType =
  | 'START'
  | 'SAFE_PLAINS'
  | 'DARK_FOREST'
  | 'NETHER_FORTRESS'
  | 'SWAMP'
  | 'END';

/** Estado de un luchador. */
export type FighterStatus = 'ACTIVE' | 'TRAPPED_IN_SWAMP';

/** Fase de la partida. */
export type GamePhase = 'SETUP' | 'ROLL_ORDER' | 'IN_PROGRESS' | 'FINISHED';

/** Tipos de clan. */
export type ClanTypeName = 'LIU_KANG' | 'RAIDEN' | 'SUB_ZERO' | 'SCORPION';

/** Dados de camino (caras personalizadas) que el clan que mueve puede invocar. */
export type PathDieName = 'D3' | 'D4' | 'D6' | 'D8';

/** Dados de pelea que el equipo atacante elige para un combate. */
export type BattleDieName = 'D4' | 'D6' | 'D8';

/** Opciones de dado de camino para el selector (con sus caras grabadas). */
export const PATH_DIE_OPTIONS: { value: PathDieName; label: string }[] = [
  { value: 'D3', label: 'd3 · 1 2 3' },
  { value: 'D4', label: 'd4 · 1 1 2 4' },
  { value: 'D6', label: 'd6 · 0 1 1 3 3 4' },
  { value: 'D8', label: 'd8 · 0 0 1 1 2 2 3 4' },
];

/** Opciones de dado de pelea para el selector (con sus caras grabadas). */
export const BATTLE_DIE_OPTIONS: { value: BattleDieName; label: string }[] = [
  { value: 'D4', label: 'd4 · 1 3 3 5' },
  { value: 'D6', label: 'd6 · 0 1 2 3 5 5' },
  { value: 'D8', label: 'd8 · 0 0 2 2 3 4 4 5' },
];

/** Lista de clanes elegibles por el jugador (para el formulario de nueva partida). */
export const CLAN_OPTIONS: { value: ClanTypeName; label: string }[] = [
  { value: 'LIU_KANG', label: 'Liu Kang (guerreros misticos)' },
  { value: 'RAIDEN', label: 'Raiden (guerreros dioses)' },
  { value: 'SUB_ZERO', label: 'Sub-Zero (guerreros de hielo)' },
  { value: 'SCORPION', label: 'Scorpion (guerreros del fuego)' },
];
