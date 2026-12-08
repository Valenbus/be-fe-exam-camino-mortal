import {
  afterNextRender,
  Component,
  DestroyRef,
  effect,
  ElementRef,
  inject,
  input,
  output,
  untracked,
  viewChild,
} from '@angular/core';
import { ClanTypeName, TileType } from '../../../../core/models/enums';
import { ClanDto, FighterDto, GameEventDto, TileDto } from '../../../../core/models/game.models';

/** Posicion dibujada (en px css) y estado visual de una ficha. */
interface RenderFighter {
  x: number;
  y: number;
  alpha: number;
  trapped: boolean;
}

/** Un paso de animacion en la cola. */
interface AnimStep {
  kind: 'move' | 'combat' | 'trap' | 'escape' | 'warden';
  duration: number;
  fighterId?: string;
  from?: { x: number; y: number };
  to?: { x: number; y: number };
  /** Valor de dado a mostrar mientras dura el movimiento (solo MOVE). */
  dice?: number | null;
  /** Salto en arco para el movimiento. */
  arc?: boolean;
  /** Casilla afectada por un efecto (combate / Warden). */
  tile?: number;
}

/** Colores de terreno por tipo de casilla (reutiliza la paleta de board.css). */
const TILE_COLORS: Record<TileType, string> = {
  START: '#8d6e63',
  SAFE_PLAINS: '#4caf50',
  DARK_FOREST: '#1b5e20',
  NETHER_FORTRESS: '#7b1f1f',
  SWAMP: '#4e6e58',
  END: '#2a2a3a',
};

/** Colores de ficha por clan (reutiliza la paleta de board.css). */
const CLAN_COLORS: Record<ClanTypeName, string> = {
  LIU_KANG: '#ffca28',
  RAIDEN: '#4fc3f7',
  SUB_ZERO: '#b3e5fc',
  SCORPION: '#ff7043',
};

/** Orden de clanes para asignar una sub-celda estable dentro de la casilla. */
const CLAN_ORDER: ClanTypeName[] = ['LIU_KANG', 'RAIDEN', 'SUB_ZERO', 'SCORPION'];

const COLUMNS = 8;
const HOP_MS = 130;
const COMBAT_MS = 320;
const TRAP_MS = 260;
const WARDEN_MS = 750;

/**
 * Tablero dibujado en un <canvas> HTML5 que **anima** lo que ocurrio en la ronda.
 *
 * <p>No contiene logica de reglas: reproduce la secuencia de {@link GameEventDto} que ya
 * resolvio el backend (movimiento casilla a casilla, dados, combates, retrocesos, pantano,
 * respawn y duelo del Warden) y, al terminar, concilia las posiciones dibujadas con el
 * estado autoritativo de los clanes. Mientras anima emite {@code animatingChange} para que
 * el contenedor bloquee la jugada del siguiente turno.</p>
 */
@Component({
  selector: 'app-board-canvas',
  imports: [],
  templateUrl: './board-canvas.html',
  styleUrl: './board-canvas.css',
})
export class BoardCanvas {
  /** Casillas del tablero. */
  readonly board = input.required<TileDto[]>();

  /** Clanes (estado autoritativo final: posiciones definitivas tras la ronda). */
  readonly clans = input.required<ClanDto[]>();

  /** Eventos de la ultima ronda a reproducir. */
  readonly events = input<GameEventDto[]>([]);

  /** True mientras se reproduce una animacion; false cuando termina. */
  readonly animatingChange = output<boolean>();

  private readonly canvasRef = viewChild<ElementRef<HTMLCanvasElement>>('cv');
  private readonly wrapRef = viewChild<ElementRef<HTMLDivElement>>('wrap');
  private readonly destroyRef = inject(DestroyRef);

  private ctx: CanvasRenderingContext2D | null = null;
  private cell = 0;
  private cssWidth = 0;
  private cssHeight = 0;

  /** Posicion dibujada de cada ficha (lo que se ve), independiente del estado final. */
  private readonly render = new Map<string, RenderFighter>();

  private queue: AnimStep[] = [];
  private current: AnimStep | null = null;
  private stepStart = 0;
  private stepT = 0;
  private rafId: number | null = null;
  private running = false;

  /** Lote de eventos pendiente de procesar si el canvas aun no esta inicializado. */
  private pendingBatch: GameEventDto[] | null = null;
  private lastBatch: GameEventDto[] | null = null;
  private readonly resizeHandler = () => this.resize();

  constructor() {
    // Cada vez que cambian los eventos (un nuevo turno), reproducir su animacion.
    effect(() => {
      const evts = this.events();
      if (evts === this.lastBatch) {
        return;
      }
      this.lastBatch = evts;
      if (!this.ctx) {
        this.pendingBatch = evts;
        return;
      }
      this.processBatch(evts);
    });

    afterNextRender(() => this.init());

    this.destroyRef.onDestroy(() => {
      if (this.rafId !== null) {
        cancelAnimationFrame(this.rafId);
      }
      window.removeEventListener('resize', this.resizeHandler);
    });
  }

  // --- Inicializacion y dimensionado --------------------------------------------------

  private init(): void {
    const canvas = this.canvasRef()?.nativeElement;
    if (!canvas) {
      return;
    }
    this.ctx = canvas.getContext('2d');
    window.addEventListener('resize', this.resizeHandler);
    this.resize();
    this.seedFromState();
    this.draw();

    const pending = this.pendingBatch ?? untracked(() => this.events());
    this.pendingBatch = null;
    if (pending && pending.length) {
      this.processBatch(pending);
    }
  }

  private resize(): void {
    const canvas = this.canvasRef()?.nativeElement;
    const wrap = this.wrapRef()?.nativeElement;
    if (!canvas || !wrap || !this.ctx) {
      return;
    }
    const rows = Math.ceil((this.board()?.length ?? 31) / COLUMNS);
    const dpr = window.devicePixelRatio || 1;
    this.cssWidth = wrap.clientWidth || 720;
    this.cell = this.cssWidth / COLUMNS;
    this.cssHeight = this.cell * rows;
    canvas.width = Math.round(this.cssWidth * dpr);
    canvas.height = Math.round(this.cssHeight * dpr);
    this.ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    // Al cambiar de escala, reanclar las fichas que no se estan moviendo.
    if (!this.running) {
      this.seedFromState();
      this.draw();
    }
  }

  // --- Geometria ----------------------------------------------------------------------

  /** Esquina superior izquierda de una casilla (camino en serpentina de 8 columnas). */
  private tileTopLeft(index: number): { x: number; y: number } {
    const row = Math.floor(index / COLUMNS);
    const col = row % 2 === 0 ? index % COLUMNS : COLUMNS - 1 - (index % COLUMNS);
    return { x: col * this.cell, y: row * this.cell };
  }

  /** Centro de la sub-celda estable de un luchador dentro de una casilla. */
  private slotCenter(index: number, clan: ClanTypeName, number: number): { x: number; y: number } {
    const { x, y } = this.tileTopLeft(index);
    const slot = this.clanIdx(clan) * 4 + (number - 1); // 0..15
    const sCol = slot % 4;
    const sRow = Math.floor(slot / 4);
    const gridLeft = x + this.cell * 0.08;
    const gridTop = y + this.cell * 0.32;
    const sub = (this.cell * 0.84) / 4;
    return {
      x: gridLeft + sub * (sCol + 0.5),
      y: gridTop + sub * (sRow + 0.5),
    };
  }

  private clanIdx(clan: ClanTypeName): number {
    const i = CLAN_ORDER.indexOf(clan);
    return i < 0 ? 0 : i;
  }

  private tokenRadius(): number {
    return (this.cell * 0.84) / 4 / 2 - 1;
  }

  // --- Construccion de la animacion ---------------------------------------------------

  /** Ancla todas las fichas a su posicion autoritativa (snap, sin animar). */
  private seedFromState(): void {
    for (const clan of this.clans()) {
      for (const f of clan.fighters) {
        const c = this.slotCenter(f.position, f.clan, f.number);
        this.render.set(f.id, {
          x: c.x,
          y: c.y,
          alpha: f.status === 'TRAPPED_IN_SWAMP' ? 0.6 : 1,
          trapped: f.status === 'TRAPPED_IN_SWAMP',
        });
      }
    }
  }

  private processBatch(evts: GameEventDto[]): void {
    const clans = untracked(() => this.clans());

    // Sembrar las fichas desconocidas: las que se mueven, desde el fromTile de su primer
    // evento; las quietas, desde su posicion autoritativa.
    const firstFrom = new Map<string, number>();
    for (const e of evts) {
      if (e.fighterId && e.fromTile != null && !firstFrom.has(e.fighterId)) {
        firstFrom.set(e.fighterId, e.fromTile);
      }
    }
    const byId = new Map<string, FighterDto>();
    for (const clan of clans) {
      for (const f of clan.fighters) {
        byId.set(f.id, f);
        if (!this.render.has(f.id)) {
          const seedTile = firstFrom.has(f.id) ? firstFrom.get(f.id)! : f.position;
          const c = this.slotCenter(seedTile, f.clan, f.number);
          this.render.set(f.id, { x: c.x, y: c.y, alpha: 1, trapped: false });
        }
      }
    }

    // Si arrancamos en frio, anclar a su casilla de origen las fichas que se van a mover
    // (el estado autoritativo ya las tiene en su posicion final, asi que evitamos el salto).
    if (!this.running) {
      for (const [id, tile] of firstFrom) {
        const f = byId.get(id);
        const r = this.render.get(id);
        if (f && r) {
          const c = this.slotCenter(tile, f.clan, f.number);
          r.x = c.x;
          r.y = c.y;
        }
      }
    }

    const steps: AnimStep[] = [];
    for (const e of evts) {
      this.buildSteps(e, byId, steps);
    }

    if (steps.length === 0) {
      this.finishBatch();
      return;
    }
    this.queue.push(...steps);
    if (!this.running) {
      this.running = true;
      this.animatingChange.emit(true);
      this.rafId = requestAnimationFrame((ts) => this.frame(ts));
    }
  }

  private buildSteps(e: GameEventDto, byId: Map<string, FighterDto>, out: AnimStep[]): void {
    switch (e.type) {
      case 'MOVE':
      case 'FORCED_RETREAT':
      case 'RESPAWN':
        if (e.fighterId) {
          const f = byId.get(e.fighterId);
          if (f) {
            this.pushMove(f, e.fromTile, e.toTile, e.type === 'MOVE' ? e.diceValue : null, out);
          }
        }
        break;
      case 'COMBAT': {
        const tile = e.toTile ?? e.fromTile;
        if (tile != null) {
          out.push({ kind: 'combat', duration: COMBAT_MS, tile });
        }
        break;
      }
      case 'SWAMP_TRAP':
        if (e.fighterId) {
          out.push({ kind: 'trap', duration: TRAP_MS, fighterId: e.fighterId });
        }
        break;
      case 'SWAMP_ESCAPE':
        if (e.fighterId) {
          out.push({ kind: 'escape', duration: TRAP_MS, fighterId: e.fighterId });
        }
        break;
      case 'WARDEN_DUEL':
        out.push({ kind: 'warden', duration: WARDEN_MS, tile: e.toTile ?? 30 });
        break;
      default:
        // TURN_ORDER, TURN_STARTED, TURN_SKIPPED, LIFE_LOST, CLAN_ELIMINATED, GAME_OVER,
        // DICE_ROLL: narracion; no mueven fichas (se reflejan en el estado / paneles).
        break;
    }
  }

  /** Genera saltos casilla a casilla (o un deslizamiento) para un luchador. */
  private pushMove(
    f: FighterDto,
    fromTile: number | null,
    toTile: number | null,
    dice: number | null,
    out: AnimStep[],
  ): void {
    if (toTile == null) {
      return;
    }
    if (fromTile != null && fromTile !== toTile) {
      const step = toTile > fromTile ? 1 : -1;
      let prev = fromTile;
      for (let t = fromTile + step; step > 0 ? t <= toTile : t >= toTile; t += step) {
        out.push({
          kind: 'move',
          duration: HOP_MS,
          fighterId: f.id,
          from: this.slotCenter(prev, f.clan, f.number),
          to: this.slotCenter(t, f.clan, f.number),
          dice,
          arc: true,
        });
        prev = t;
      }
      return;
    }
    // Sin fromTile (o igual al destino): un solo deslizamiento desde la posicion dibujada.
    const cur = this.render.get(f.id);
    const from = fromTile != null ? this.slotCenter(fromTile, f.clan, f.number) : cur ?? this.slotCenter(toTile, f.clan, f.number);
    out.push({
      kind: 'move',
      duration: HOP_MS * 2,
      fighterId: f.id,
      from: { x: from.x, y: from.y },
      to: this.slotCenter(toTile, f.clan, f.number),
      dice,
      arc: true,
    });
  }

  // --- Bucle de animacion -------------------------------------------------------------

  private frame(ts: number): void {
    if (!this.current) {
      this.current = this.queue.shift() ?? null;
      if (!this.current) {
        this.finishBatch();
        return;
      }
      this.stepStart = ts;
    }
    const step = this.current;
    const raw = step.duration <= 0 ? 1 : (ts - this.stepStart) / step.duration;
    this.stepT = Math.min(Math.max(raw, 0), 1);
    this.applyProgress(step, this.stepT);
    this.draw();

    if (this.stepT >= 1) {
      this.finishStep(step);
      this.current = null;
    }
    this.rafId = requestAnimationFrame((t) => this.frame(t));
  }

  private applyProgress(step: AnimStep, t: number): void {
    if (step.kind === 'move' && step.fighterId && step.from && step.to) {
      const r = this.render.get(step.fighterId);
      if (r) {
        const e = this.easeInOut(t);
        r.x = step.from.x + (step.to.x - step.from.x) * e;
        let y = step.from.y + (step.to.y - step.from.y) * e;
        if (step.arc) {
          y -= Math.sin(Math.PI * t) * this.cell * 0.18; // saltito en arco
        }
        r.y = y;
      }
    } else if ((step.kind === 'trap' || step.kind === 'escape') && step.fighterId) {
      const r = this.render.get(step.fighterId);
      if (r) {
        const target = step.kind === 'trap' ? 0.6 : 1;
        const startAlpha = step.kind === 'trap' ? 1 : 0.6;
        r.alpha = startAlpha + (target - startAlpha) * t;
      }
    }
    // combat / warden: el destello se dibuja a partir de stepT en draw().
  }

  private finishStep(step: AnimStep): void {
    if (step.kind === 'move' && step.fighterId && step.to) {
      const r = this.render.get(step.fighterId);
      if (r) {
        r.x = step.to.x;
        r.y = step.to.y;
      }
    } else if (step.kind === 'trap' && step.fighterId) {
      const r = this.render.get(step.fighterId);
      if (r) {
        r.alpha = 0.6;
        r.trapped = true;
      }
    } else if (step.kind === 'escape' && step.fighterId) {
      const r = this.render.get(step.fighterId);
      if (r) {
        r.alpha = 1;
        r.trapped = false;
      }
    }
  }

  private finishBatch(): void {
    this.running = false;
    this.current = null;
    this.queue = [];
    if (this.rafId !== null) {
      cancelAnimationFrame(this.rafId);
      this.rafId = null;
    }
    // Conciliar con el estado autoritativo y redibujar limpio.
    this.seedFromState();
    this.draw();
    this.animatingChange.emit(false);
  }

  // --- Dibujo -------------------------------------------------------------------------

  private draw(): void {
    const ctx = this.ctx;
    if (!ctx) {
      return;
    }
    ctx.clearRect(0, 0, this.cssWidth, this.cssHeight);

    // Casillas.
    for (const tile of this.board()) {
      const { x, y } = this.tileTopLeft(tile.index);
      ctx.fillStyle = TILE_COLORS[tile.type] ?? '#333';
      this.roundRect(ctx, x + 2, y + 2, this.cell - 4, this.cell - 4, 6);
      ctx.fill();
      ctx.strokeStyle = tile.type === 'END' ? '#b39ddb' : 'rgba(0,0,0,0.35)';
      ctx.lineWidth = 2;
      ctx.stroke();
      // Indice de casilla.
      ctx.fillStyle = 'rgba(244,244,244,0.85)';
      ctx.font = `bold ${Math.max(9, this.cell * 0.16)}px sans-serif`;
      ctx.textAlign = 'left';
      ctx.textBaseline = 'top';
      ctx.fillText(String(tile.index), x + 6, y + 5);
    }

    // Destello de combate / Warden (solo durante su paso).
    if (this.current && (this.current.kind === 'combat' || this.current.kind === 'warden') && this.current.tile != null) {
      this.drawFlash(ctx, this.current.tile, this.current.kind, this.stepT);
    }

    // Fichas.
    const radius = this.tokenRadius();
    for (const clan of this.clans()) {
      for (const f of clan.fighters) {
        const r = this.render.get(f.id);
        if (!r) {
          continue;
        }
        ctx.globalAlpha = r.alpha;
        ctx.beginPath();
        ctx.arc(r.x, r.y, radius, 0, Math.PI * 2);
        ctx.fillStyle = CLAN_COLORS[f.clan] ?? '#fff';
        ctx.fill();
        ctx.lineWidth = 1;
        ctx.strokeStyle = r.trapped ? '#fff' : 'rgba(0,0,0,0.5)';
        if (r.trapped) {
          ctx.setLineDash([3, 2]);
        }
        ctx.stroke();
        ctx.setLineDash([]);
        // Numero del luchador.
        ctx.globalAlpha = r.alpha;
        ctx.fillStyle = '#111';
        ctx.font = `bold ${Math.max(8, radius)}px sans-serif`;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(String(f.number), r.x, r.y + 0.5);
        ctx.globalAlpha = 1;
      }
    }

    // Globo de dado sobre la ficha en movimiento.
    if (this.current?.kind === 'move' && this.current.dice != null && this.current.fighterId) {
      const r = this.render.get(this.current.fighterId);
      if (r) {
        this.drawDice(ctx, r.x, r.y - radius - this.cell * 0.16, this.current.dice);
      }
    }
  }

  private drawFlash(
    ctx: CanvasRenderingContext2D,
    tileIndex: number,
    kind: 'combat' | 'warden',
    t: number,
  ): void {
    const { x, y } = this.tileTopLeft(tileIndex);
    const cx = x + this.cell / 2;
    const cy = y + this.cell / 2;
    const pulse = Math.sin(Math.PI * t);
    if (kind === 'combat') {
      ctx.globalAlpha = 0.55 * pulse;
      ctx.fillStyle = '#ffd54f';
      this.roundRect(ctx, x + 2, y + 2, this.cell - 4, this.cell - 4, 6);
      ctx.fill();
      ctx.globalAlpha = 1;
    } else {
      // Warden: anillo morado expandiendose.
      ctx.globalAlpha = 0.7 * (1 - t);
      ctx.strokeStyle = '#b39ddb';
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.arc(cx, cy, this.cell * 0.2 + this.cell * 0.5 * t, 0, Math.PI * 2);
      ctx.stroke();
      ctx.globalAlpha = 1;
    }
  }

  private drawDice(ctx: CanvasRenderingContext2D, cx: number, cy: number, value: number): void {
    const s = Math.max(14, this.cell * 0.26);
    ctx.globalAlpha = 1;
    ctx.fillStyle = '#fafafa';
    this.roundRect(ctx, cx - s / 2, cy - s / 2, s, s, 4);
    ctx.fill();
    ctx.strokeStyle = 'rgba(0,0,0,0.5)';
    ctx.lineWidth = 1;
    ctx.stroke();
    ctx.fillStyle = '#111';
    ctx.font = `bold ${s * 0.6}px sans-serif`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(String(value), cx, cy + 0.5);
  }

  private roundRect(
    ctx: CanvasRenderingContext2D,
    x: number,
    y: number,
    w: number,
    h: number,
    r: number,
  ): void {
    const rad = Math.min(r, w / 2, h / 2);
    ctx.beginPath();
    ctx.moveTo(x + rad, y);
    ctx.arcTo(x + w, y, x + w, y + h, rad);
    ctx.arcTo(x + w, y + h, x, y + h, rad);
    ctx.arcTo(x, y + h, x, y, rad);
    ctx.arcTo(x, y, x + w, y, rad);
    ctx.closePath();
  }

  private easeInOut(t: number): number {
    return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
  }
}
