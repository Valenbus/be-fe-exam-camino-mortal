import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import {
  BATTLE_DIE_OPTIONS,
  BattleDieName,
  CLAN_OPTIONS,
  ClanTypeName,
  PATH_DIE_OPTIONS,
  PathDieName,
} from '../../../core/models/enums';
import { ClanDto, GameEventDto, GameStateResponse } from '../../../core/models/game.models';
import { AuthService } from '../../../core/services/auth.service';
import { GameService } from '../../../core/services/game.service';
import { BoardCanvas } from '../components/board-canvas/board-canvas';
import { EventLog } from '../components/event-log/event-log';
import { EventModal } from '../components/event-modal/event-modal';
import { FighterPicker } from '../components/fighter-picker/fighter-picker';
import { LivesPanel } from '../components/lives-panel/lives-panel';

/**
 * Contenedor inteligente de la partida: es el unico componente del juego que habla
 * con los servicios. Guarda el estado en signals (solo presentacion), lo reparte a
 * los componentes hijos y reacciona a la eleccion del jugador.
 */
@Component({
  selector: 'app-game-page',
  imports: [BoardCanvas, LivesPanel, FighterPicker, EventLog, EventModal],
  templateUrl: './game-page.html',
  styleUrl: './game-page.css',
})
export class GamePage {
  private readonly gameService = inject(GameService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly clanOptions = CLAN_OPTIONS;
  readonly pathDieOptions = PATH_DIE_OPTIONS;
  readonly battleDieOptions = BATTLE_DIE_OPTIONS;
  readonly username = this.auth.username;

  /** Dado de camino que el jugador invoca para mover (lo elige antes de jugar). */
  readonly selectedPathDie = signal<PathDieName>('D6');

  /** Dado de pelea que el jugador usara si su movimiento desata un combate (como atacante). */
  readonly selectedBattleDie = signal<BattleDieName>('D4');

  /** Estado actual de la partida (lo que dijo el backend). */
  readonly state = signal<GameStateResponse | null>(null);

  /** Eventos acumulados a lo largo de la partida. */
  readonly events = signal<GameEventDto[]>([]);

  /** Hay una peticion en curso (bloquea el selector). */
  readonly submitting = signal(false);

  /** El tablero esta reproduciendo la animacion de la ronda (bloquea el selector). */
  readonly animating = signal(false);

  /** Error a mostrar, si lo hubo. */
  readonly error = signal<string | null>(null);

  /** Clan controlado por el jugador. */
  readonly humanClan = computed<ClanDto | null>(
    () => this.state()?.clans.find((clan) => clan.human) ?? null,
  );

  /** True si la partida espera una jugada del jugador. */
  readonly awaitingHuman = computed(() => this.state()?.awaitingHuman ?? false);

  /** True si la partida termino. */
  readonly finished = computed(() => this.state()?.phase === 'FINISHED');

  /** Clan campeon (si la partida termino). */
  readonly winningClan = computed<ClanDto | null>(() => {
    const state = this.state();
    if (!state?.winningClan) {
      return null;
    }
    return state.clans.find((clan) => clan.type === state.winningClan) ?? null;
  });

  /** Nombre del clan cuyo turno es el actual. */
  readonly currentClanName = computed<string | null>(() => {
    const state = this.state();
    if (!state?.currentClan) {
      return null;
    }
    return state.clans.find((clan) => clan.type === state.currentClan)?.displayName ?? null;
  });

  /** El selector se deshabilita mientras juega la maquina, hay una peticion o se anima. */
  readonly pickerDisabled = computed(
    () => this.submitting() || this.animating() || !this.awaitingHuman(),
  );

  /** Crea una partida nueva con el clan elegido. */
  startGame(clan: ClanTypeName): void {
    this.submitting.set(true);
    this.error.set(null);
    this.gameService
      .createGame(clan)
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: (response) => {
          this.state.set(response);
          this.events.set([...response.recentEvents]);
        },
        error: () => this.error.set('No se pudo crear la partida.'),
      });
  }

  /** Actualiza el dado de camino elegido. */
  onPathDieChange(value: string): void {
    this.selectedPathDie.set(value as PathDieName);
  }

  /** Actualiza el dado de pelea elegido. */
  onBattleDieChange(value: string): void {
    this.selectedBattleDie.set(value as BattleDieName);
  }

  /** Envia la eleccion del luchador y los dados al backend. */
  onPick(fighterId: string): void {
    const game = this.state();
    if (!game) {
      return;
    }
    this.submitting.set(true);
    this.error.set(null);
    this.gameService
      .submitTurn(game.gameId, fighterId, this.selectedPathDie(), this.selectedBattleDie())
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: (response) => {
          this.state.set(response);
          this.events.update((previous) => [...previous, ...response.recentEvents]);
        },
        error: (err) => this.error.set(err?.error?.message ?? 'No se pudo jugar el turno.'),
      });
  }

  /** Vuelve a la pantalla de seleccion de clan para empezar otra partida. */
  newGame(): void {
    this.state.set(null);
    this.events.set([]);
    this.error.set(null);
  }

  /** Cierra la sesion. */
  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
