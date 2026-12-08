import { Component, computed, input } from '@angular/core';
import { ClanDto, FighterDto, TileDto } from '../../../../core/models/game.models';

/**
 * Componente de presentacion del tablero: dibuja las 31 casillas y, sobre cada una,
 * las fichas de los luchadores que la ocupan. No tiene logica de juego.
 */
@Component({
  selector: 'app-board',
  imports: [],
  templateUrl: './board.html',
  styleUrl: './board.css',
})
export class Board {
  /** Casillas del tablero. */
  readonly board = input.required<TileDto[]>();

  /** Clanes (para ubicar sus luchadores en las casillas). */
  readonly clans = input.required<ClanDto[]>();

  /** Indice posicion -> luchadores en esa casilla. */
  private readonly fightersByTile = computed(() => {
    const map = new Map<number, FighterDto[]>();
    for (const clan of this.clans()) {
      for (const fighter of clan.fighters) {
        const list = map.get(fighter.position) ?? [];
        list.push(fighter);
        map.set(fighter.position, list);
      }
    }
    return map;
  });

  /** Luchadores ubicados en una casilla. */
  fightersOn(index: number): FighterDto[] {
    return this.fightersByTile().get(index) ?? [];
  }

  /** Clase CSS de una casilla segun su tipo de terreno. */
  tileClass(type: string): string {
    return 'tile tile-' + type.toLowerCase();
  }

  /** Clase CSS de una ficha segun su clan. */
  tokenClass(clan: string): string {
    return 'token token-' + clan.toLowerCase();
  }
}
