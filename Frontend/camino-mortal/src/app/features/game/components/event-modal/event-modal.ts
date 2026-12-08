import { Component, OnDestroy, computed, effect, input, signal } from '@angular/core';
import { GameEventDto, TileDto } from '../../../../core/models/game.models';

/** Tipos de evento que cambian el rumbo de la partida (se resaltan como "momento clave"). */
const IMPORTANT_EVENTS = new Set<string>([
  'COMBAT',
  'FORCED_RETREAT',
  'LIFE_LOST',
  'WARDEN_DUEL',
  'CLAN_ELIMINATED',
  'GAME_OVER',
  'SWAMP_TRAP',
]);

/**
 * Modal que narra, evento por evento, lo que ocurre en cada ronda: que clan jugo,
 * que valor de dado le toco, a que tierra llego y los momentos clave que cambian el
 * rumbo de la partida.
 *
 * Es autonomo: cuando llega una ronda nueva de eventos (cambia la referencia del
 * arreglo de entrada) se reinicia, se muestra y avanza automaticamente; el jugador
 * tambien puede navegarlo o cerrarlo a mano.
 */
@Component({
  selector: 'app-event-modal',
  imports: [],
  templateUrl: './event-modal.html',
  styleUrl: './event-modal.css',
})
export class EventModal implements OnDestroy {
  /** Eventos de la ronda a narrar. */
  readonly events = input.required<GameEventDto[]>();

  /** Tablero, para resolver el nombre de la tierra a partir del indice de casilla. */
  readonly board = input.required<TileDto[]>();

  /** Indice del evento mostrado. */
  readonly index = signal(0);

  /** Si el modal esta visible. */
  readonly visible = signal(false);

  /** Si el avance automatico esta pausado. */
  readonly paused = signal(false);

  private lastEventsRef: GameEventDto[] | null = null;
  private readonly timer: ReturnType<typeof setInterval>;

  constructor() {
    // Al llegar una ronda nueva, reiniciar y mostrar.
    effect(() => {
      const events = this.events();
      if (events !== this.lastEventsRef) {
        this.lastEventsRef = events;
        this.index.set(0);
        this.paused.set(false);
        this.visible.set(events.length > 0);
      }
    });

    // Avance automatico (se detiene en el ultimo evento; el jugador cierra a mano).
    this.timer = setInterval(() => {
      if (this.visible() && !this.paused() && !this.isLast()) {
        this.index.update((i) => i + 1);
      }
    }, 2200);
  }

  ngOnDestroy(): void {
    clearInterval(this.timer);
  }

  /** Evento actualmente mostrado. */
  readonly current = computed<GameEventDto | null>(() => this.events()[this.index()] ?? null);

  /** Cantidad total de eventos de la ronda. */
  readonly total = computed(() => this.events().length);

  readonly isLast = computed(() => this.index() >= this.total() - 1);
  readonly isFirst = computed(() => this.index() === 0);

  /** Avanza al siguiente evento; si es el ultimo, cierra. */
  next(): void {
    if (this.isLast()) {
      this.close();
    } else {
      this.index.update((i) => i + 1);
    }
  }

  /** Retrocede al evento anterior. */
  prev(): void {
    if (!this.isFirst()) {
      this.index.update((i) => i - 1);
    }
  }

  /** Cierra el modal. */
  close(): void {
    this.visible.set(false);
  }

  /** Pausa o reanuda el avance automatico. */
  togglePause(): void {
    this.paused.update((p) => !p);
  }

  /** Nombre de la tierra de una casilla (o null si no aplica). */
  terrain(tile: number | null | undefined): string | null {
    if (tile === null || tile === undefined) {
      return null;
    }
    return this.board().find((t) => t.index === tile)?.displayName ?? null;
  }

  /** True si el evento cambia el rumbo de la partida. */
  isImportant(type: string): boolean {
    return IMPORTANT_EVENTS.has(type);
  }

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
      case 'TURN_STARTED':
        return '▶️';
      case 'TURN_SKIPPED':
        return '⏭️';
      default:
        return '•';
    }
  }

  /** Titulo legible segun el tipo de evento. */
  title(type: string): string {
    switch (type) {
      case 'TURN_ORDER':
        return 'Sorteo del destino';
      case 'TURN_STARTED':
        return 'Turno';
      case 'TURN_SKIPPED':
        return 'Turno salteado';
      case 'DICE_ROLL':
      case 'MOVE':
        return 'Movimiento';
      case 'COMBAT':
        return 'Combate';
      case 'FORCED_RETREAT':
        return 'Retroceso';
      case 'SWAMP_TRAP':
        return 'Pantano';
      case 'SWAMP_ESCAPE':
        return 'Escape del pantano';
      case 'LIFE_LOST':
        return 'Vida perdida';
      case 'RESPAWN':
        return 'Renacimiento';
      case 'WARDEN_DUEL':
        return 'Duelo con el Warden';
      case 'CLAN_ELIMINATED':
        return 'Clan eliminado';
      case 'GAME_OVER':
        return 'Fin de la partida';
      default:
        return 'Evento';
    }
  }
}
