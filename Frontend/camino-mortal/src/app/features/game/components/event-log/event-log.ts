import { Component, input } from '@angular/core';
import { GameEventDto } from '../../../../core/models/game.models';

/**
 * Registro de eventos: narra lo ocurrido en la partida (tiradas, combates, etc.).
 * El texto lo redacta el backend; el componente solo lo muestra.
 */
@Component({
  selector: 'app-event-log',
  imports: [],
  templateUrl: './event-log.html',
  styleUrl: './event-log.css',
})
export class EventLog {
  /** Eventos a mostrar (mas reciente al final). */
  readonly events = input.required<GameEventDto[]>();

  /** Icono segun el tipo de evento. */
  icon(type: string): string {
    switch (type) {
      case 'DICE_ROLL':
      case 'MOVE':
        return '🎲';
      case 'COMBAT':
        return '⚔️';
      case 'FORCED_RETREAT':
        return '↩️';
      case 'SWAMP_TRAP':
        return '🕸️';
      case 'SWAMP_ESCAPE':
        return '🏃';
      case 'LIFE_LOST':
        return '💔';
      case 'RESPAWN':
        return '🛖';
      case 'WARDEN_DUEL':
        return '👹';
      case 'CLAN_ELIMINATED':
        return '☠️';
      case 'GAME_OVER':
        return '🏆';
      case 'TURN_ORDER':
        return '🎯';
      default:
        return '•';
    }
  }
}
