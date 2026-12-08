import { Component, input } from '@angular/core';
import { ClanDto } from '../../../../core/models/game.models';

/**
 * Panel de presentacion con las vidas de cada clan. Resalta al clan humano y al clan
 * cuyo turno es el actual.
 */
@Component({
  selector: 'app-lives-panel',
  imports: [],
  templateUrl: './lives-panel.html',
  styleUrl: './lives-panel.css',
})
export class LivesPanel {
  /** Clanes a mostrar. */
  readonly clans = input.required<ClanDto[]>();

  /** Clan cuyo turno es el actual (para resaltarlo). */
  readonly currentClan = input<string | null>(null);

  /** Devuelve un arreglo del tamaño indicado para dibujar los corazones de vida. */
  hearts(lives: number): number[] {
    return Array.from({ length: lives });
  }

  tokenClass(clan: string): string {
    return 'dot dot-' + clan.toLowerCase();
  }
}
